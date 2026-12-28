package com.newsradar.service;

import com.newsradar.dto.FetchSummary;
import com.newsradar.model.Article;
import com.newsradar.model.Favorite;
import com.newsradar.model.FetchLog;
import com.newsradar.model.Notification;
import com.newsradar.model.Rule;
import com.newsradar.model.Source;
import com.newsradar.repository.ArticleRepository;
import com.newsradar.repository.FavoriteRepository;
import com.newsradar.repository.FetchLogRepository;
import com.newsradar.repository.NotificationRepository;
import com.newsradar.repository.RuleRepository;
import com.newsradar.repository.SourceRepository;
import com.rometools.rome.feed.synd.SyndEntry;
import com.rometools.rome.feed.synd.SyndFeed;
import com.rometools.rome.io.SyndFeedInput;
import com.rometools.rome.io.XmlReader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.ObjectMapper;

import java.io.ByteArrayInputStream;
import java.net.InetSocketAddress;
import java.net.Proxy;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * 抓取器：把 RSS 源 / GitHub 热门仓库抓回来，去重后写入 article，再跑一遍规则哨兵。
 *  - 定时：每天 08:00 自动抓全部启用的源（@Scheduled）
 *  - 手动：管理员点「立即抓取」也能触发（POST /api/admin/fetch/run）
 *  - 失败隔离：单个源出错只写 fetch_log，不中断其它源
 */
@Service
public class FetchService {

    private static final Logger log = LoggerFactory.getLogger(FetchService.class);
    private static final int MAX_PER_FETCH = 30;

    private final SourceRepository sourceRepository;
    private final ArticleRepository articleRepository;
    private final FetchLogRepository fetchLogRepository;
    private final RuleRepository ruleRepository;
    private final FavoriteRepository favoriteRepository;
    private final NotificationRepository notificationRepository;
    private final KeywordStatService keywordStatService;
    private final ObjectMapper objectMapper;

    @Value("${app-proxy.host:127.0.0.1}")
    private String proxyHost;

    @Value("${app-proxy.port:7890}")
    private int proxyPort;

    @Value("${github.token:}")
    private String githubToken;

    public FetchService(SourceRepository sourceRepository, ArticleRepository articleRepository,
                        FetchLogRepository fetchLogRepository, RuleRepository ruleRepository,
                        FavoriteRepository favoriteRepository, NotificationRepository notificationRepository,
                        KeywordStatService keywordStatService, ObjectMapper objectMapper) {
        this.sourceRepository = sourceRepository;
        this.articleRepository = articleRepository;
        this.fetchLogRepository = fetchLogRepository;
        this.ruleRepository = ruleRepository;
        this.favoriteRepository = favoriteRepository;
        this.notificationRepository = notificationRepository;
        this.keywordStatService = keywordStatService;
        this.objectMapper = objectMapper;
    }

    // ---------- 定时任务 ----------

    /** 每天 08:00 自动抓取所有启用的源 */
    @Scheduled(cron = "0 0 8 * * *")
    public void scheduledFetch() {
        log.info("[定时任务] 开始抓取");
        FetchSummary summary = fetchAll();
        log.info("[定时任务] 抓取完成: {}", summary);
    }

    /** 每天 08:30 兜底再统计一次当天的热词（防机器 08:00 时没开机） */
    @Scheduled(cron = "0 30 8 * * *")
    public void scheduledAggregate() {
        try {
            keywordStatService.aggregate(LocalDate.now());
        } catch (Exception e) {
            log.warn("[定时任务] 热词统计失败", e);
        }
    }

    // ---------- 抓取入口 ----------

    /** 抓所有启用的源；抓完自动统计今天的热词 */
    public FetchSummary fetchAll() {
        List<Source> sources = sourceRepository.findByEnabledTrue();
        int success = 0, failed = 0, newArticles = 0;
        for (Source s : sources) {
            FetchLog fl = fetchOne(s);
            if ("SUCCESS".equals(fl.getStatus())) {
                success++;
                newArticles += fl.getNewCount() == null ? 0 : fl.getNewCount();
            } else {
                failed++;
            }
        }
        try {
            keywordStatService.aggregate(LocalDate.now());
        } catch (Exception e) {
            log.warn("热词统计失败", e);
        }
        return new FetchSummary(sources.size(), success, failed, newArticles);
    }

    /** 抓单个源：任何异常都写进 fetch_log，不往外抛 */
    public FetchLog fetchOne(Source source) {
        FetchLog fl = new FetchLog();
        fl.setSourceId(source.getId());
        fl.setStartedAt(LocalDateTime.now());
        int added = 0;
        try {
            List<FetchedItem> items = switch (source.getKind() == null ? "" : source.getKind()) {
                case "GITHUB_API" -> fetchGithub(source);
                case "RSS" -> fetchRss(source);
                default -> throw new IllegalArgumentException("不支持的源类型: " + source.getKind());
            };
            for (FetchedItem item : items) {
                if (isBlank(item.title()) || isBlank(item.url())) {
                    continue;
                }
                if (item.url().length() > 500) {
                    continue;
                }
                if (articleRepository.existsByUrl(item.url())) {
                    continue;
                }
                Article a = new Article();
                a.setSourceId(source.getId());
                a.setTitle(truncate(item.title(), 300));
                a.setUrl(item.url());
                a.setSummary(truncate(item.summary(), 1000));
                a.setCategory(classify(item.title() + " " + (item.summary() == null ? "" : item.summary())));
                a.setPublishedAt(item.publishedAt() != null ? item.publishedAt() : LocalDateTime.now());
                articleRepository.save(a);
                added++;
                applyRules(a);
            }
            fl.setStatus("SUCCESS");
            fl.setNewCount(added);
            fl.setMessage("抓到 " + items.size() + " 条，新增 " + added + " 条");
            source.setLastFetchAt(LocalDateTime.now());
            sourceRepository.save(source);
        } catch (Exception e) {
            fl.setStatus("FAILED");
            fl.setNewCount(added);
            fl.setMessage(truncate(e.getClass().getSimpleName() + ": " + e.getMessage(), 500));
            log.warn("抓取失败 source={} url={} 原因={}", source.getName(), source.getUrl(), e.toString());
        }
        fl.setFinishedAt(LocalDateTime.now());
        return fetchLogRepository.save(fl);
    }

    // ---------- 规则哨兵：新资讯入库后逐条匹配 ----------

    private void applyRules(Article article) {
        List<Rule> rules = ruleRepository.findByEnabledTrue();
        for (Rule r : rules) {
            if (!matches(r, article)) {
                continue;
            }
            if (Boolean.TRUE.equals(r.getAutoFavorite())
                    && !favoriteRepository.existsByUserIdAndArticleId(r.getUserId(), article.getId())) {
                Favorite f = new Favorite();
                f.setUserId(r.getUserId());
                f.setArticleId(article.getId());
                favoriteRepository.save(f);
            }
            if (Boolean.TRUE.equals(r.getNotify())) {
                Notification n = new Notification();
                n.setUserId(r.getUserId());
                n.setRuleId(r.getId());
                n.setArticleId(article.getId());
                n.setContent(truncate("规则「" + r.getName() + "」命中：" + article.getTitle(), 300));
                notificationRepository.save(n);
            }
        }
    }

    private boolean matches(Rule r, Article a) {
        if (!isBlank(r.getKeyword()) && !a.getTitle().toLowerCase(Locale.ROOT)
                .contains(r.getKeyword().trim().toLowerCase(Locale.ROOT))) {
            return false;
        }
        if (r.getSourceId() != null && !r.getSourceId().equals(a.getSourceId())) {
            return false;
        }
        if (!isBlank(r.getCategory()) && !r.getCategory().equals(a.getCategory())) {
            return false;
        }
        return true;
    }

    // ---------- RSS ----------

    private List<FetchedItem> fetchRss(Source source) throws Exception {
        // 拿字节流而不是 String：RSS 的 HTTP 头经常不带 charset，直接转 String 会把 UTF-8 中文解成乱码；
        // 交给 ROME 的 XmlReader，它会按 XML 声明里的 encoding 自己检测（UTF-8 / GBK 都行）
        byte[] bytes = clientFor(source).get().uri(source.getUrl()).retrieve().body(byte[].class);
        if (bytes == null || bytes.length == 0) {
            throw new IllegalStateException("RSS 内容为空");
        }
        SyndFeed feed = new SyndFeedInput().build(new XmlReader(new ByteArrayInputStream(bytes)));
        List<FetchedItem> items = new ArrayList<>();
        for (SyndEntry entry : feed.getEntries()) {
            if (items.size() >= MAX_PER_FETCH) {
                break;
            }
            LocalDateTime published = toLocal(entry.getPublishedDate() != null
                    ? entry.getPublishedDate().toInstant()
                    : (entry.getUpdatedDate() != null ? entry.getUpdatedDate().toInstant() : null));
            String summary = entry.getDescription() == null ? null : entry.getDescription().getValue();
            items.add(new FetchedItem(entry.getTitle(), entry.getLink(), stripHtml(summary), published));
        }
        return items;
    }

    // ---------- GitHub 搜索 API（JSON） ----------

    private List<FetchedItem> fetchGithub(Source source) {
        RestClient.RequestHeadersSpec<?> spec = clientFor(source).get().uri(source.getUrl())
                .header("Accept", "application/vnd.github+json");
        if (!isBlank(githubToken)) {
            spec = spec.header("Authorization", "Bearer " + githubToken.trim());
        }
        String body = spec.retrieve().body(String.class);
        List<FetchedItem> items = new ArrayList<>();
        if (body == null || body.isBlank()) {
            return items;
        }
        Map<?, ?> root = objectMapper.readValue(body, Map.class);
        Object arrObj = root.get("items");
        if (arrObj instanceof List<?> arr) {
            for (Object o : arr) {
                if (items.size() >= MAX_PER_FETCH) {
                    break;
                }
                if (!(o instanceof Map<?, ?> m)) {
                    continue;
                }
                items.add(new FetchedItem(asString(m.get("full_name")), asString(m.get("html_url")),
                        asString(m.get("description")), parseIso(asString(m.get("created_at")))));
            }
        }
        return items;
    }

    // ---------- 工具方法 ----------

    /** 按源配置构造 RestClient：超时 5s/10s；use_proxy=1 的源才走代理 */
    private RestClient clientFor(Source source) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(5));
        factory.setReadTimeout(Duration.ofSeconds(10));
        if (Boolean.TRUE.equals(source.getUseProxy())) {
            factory.setProxy(new Proxy(Proxy.Type.HTTP, new InetSocketAddress(proxyHost, proxyPort)));
        }
        return RestClient.builder()
                .requestFactory(factory)
                .defaultHeader("User-Agent", "ai-news-radar-course-design/1.0")
                .build();
    }

    private record FetchedItem(String title, String url, String summary, LocalDateTime publishedAt) {
    }

    private static final Map<String, List<String>> CATEGORY_WORDS = new LinkedHashMap<>();

    static {
        CATEGORY_WORDS.put("AI", List.of("ai", "人工智能", "大模型", "llm", "gpt", "机器学习", "深度学习",
                "智能体", "算力", "模型", "agent", "神经网络", "aigc"));
        CATEGORY_WORDS.put("开发", List.of("java", "python", "前端", "后端", "开发", "程序员", "代码",
                "github", "开源", "spring", "vue", "数据库", "算法", "编程", "架构", "linux", "docker"));
        CATEGORY_WORDS.put("商业", List.of("融资", "财报", "营收", "上市", "收购", "投资", "估值", "ipo"));
    }

    /** 很土的分类规则：标题/摘要里命中哪个词表就归到哪类（够课设用） */
    private static String classify(String text) {
        if (text == null) return "其他";
        String lower = text.toLowerCase(Locale.ROOT);
        for (Map.Entry<String, List<String>> e : CATEGORY_WORDS.entrySet()) {
            for (String w : e.getValue()) {
                if (lower.contains(w)) return e.getKey();
            }
        }
        return "其他";
    }

    private static String stripHtml(String s) {
        if (s == null) return null;
        return s.replaceAll("<[^>]+>", " ")
                .replace("&nbsp;", " ").replace("&amp;", "&")
                .replace("&lt;", "<").replace("&gt;", ">")
                .replace("&quot;", "\"").replace("&#39;", "'")
                .replaceAll("\\s+", " ").trim();
    }

    private static LocalDateTime toLocal(Instant instant) {
        return instant == null ? null : LocalDateTime.ofInstant(instant, ZoneId.systemDefault());
    }

    private static LocalDateTime parseIso(String iso) {
        try {
            return iso == null ? null : LocalDateTime.ofInstant(Instant.parse(iso), ZoneId.systemDefault());
        } catch (Exception e) {
            return null;
        }
    }

    private static String asString(Object o) {
        return o == null ? null : String.valueOf(o);
    }

    private static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }

    private static String truncate(String s, int max) {
        if (s == null) return null;
        return s.length() <= max ? s : s.substring(0, max);
    }
}
