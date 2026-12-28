package com.newsradar.service;

import com.newsradar.dto.HotWordVO;
import com.newsradar.dto.TrendPoint;
import com.newsradar.model.Article;
import com.newsradar.model.KeywordStat;
import com.newsradar.model.Subscription;
import com.newsradar.repository.ArticleRepository;
import com.newsradar.repository.KeywordStatRepository;
import com.newsradar.repository.SubscriptionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** 热词雷达：每天聚合一次标题关键词计数；对外提供「热词飙升榜」和「关键词趋势」 */
@Service
public class KeywordStatService {

    private final ArticleRepository articleRepository;
    private final KeywordStatRepository keywordStatRepository;
    private final SubscriptionRepository subscriptionRepository;

    public KeywordStatService(ArticleRepository articleRepository, KeywordStatRepository keywordStatRepository,
                              SubscriptionRepository subscriptionRepository) {
        this.articleRepository = articleRepository;
        this.keywordStatRepository = keywordStatRepository;
        this.subscriptionRepository = subscriptionRepository;
    }

    /** 统计某一天抓到的所有资讯标题，把关键词计数写进 keyword_stat（可重复执行，先删后插） */
    @Transactional
    public int aggregate(LocalDate date) {
        LocalDateTime start = date.atStartOfDay();
        LocalDateTime end = date.plusDays(1).atStartOfDay();
        List<Article> articles = articleRepository.findByFetchedAtBetween(start, end);

        List<String> extra = subscriptionRepository.findAll().stream().map(Subscription::getKeyword).toList();
        Map<String, Integer> counts = new HashMap<>();
        for (Article a : articles) {
            KeywordExtractor.extract(a.getTitle(), extra).forEach((k, v) -> counts.merge(k, v, Integer::sum));
        }

        keywordStatRepository.deleteByStatDate(date);
        List<KeywordStat> rows = new ArrayList<>();
        for (Map.Entry<String, Integer> e : counts.entrySet()) {
            KeywordStat s = new KeywordStat();
            s.setStatDate(date);
            s.setKeyword(e.getKey());
            s.setCount(e.getValue());
            rows.add(s);
        }
        keywordStatRepository.saveAll(rows);
        return rows.size();
    }

    /** 热词飙升榜：近 days 天的出现次数 Top10，附上一个同样长度周期的环比增长率 */
    public List<HotWordVO> hot(int days) {
        int d = clampDays(days);
        LocalDate today = LocalDate.now();
        LocalDate curStart = today.minusDays(d - 1);
        LocalDate prevEnd = curStart.minusDays(1);
        LocalDate prevStart = prevEnd.minusDays(d - 1);

        Map<String, Integer> cur = sumBetween(curStart, today);
        Map<String, Integer> prev = sumBetween(prevStart, prevEnd);

        return cur.entrySet().stream()
                .sorted(Comparator.comparingInt((Map.Entry<String, Integer> e) -> e.getValue()).reversed()
                        .thenComparing(Map.Entry::getKey))
                .limit(10)
                .map(e -> {
                    int c = e.getValue();
                    int p = prev.getOrDefault(e.getKey(), 0);
                    int growth = p == 0 ? 100 : Math.round((c - p) * 100f / p);
                    return new HotWordVO(e.getKey(), c, p, growth);
                })
                .toList();
    }

    /** 某个关键词近 days 天的每日出现次数（缺失的日期补 0） */
    public List<TrendPoint> trend(String keyword, int days) {
        int d = clampDays(days);
        String kw = normalize(keyword);
        LocalDate today = LocalDate.now();
        LocalDate start = today.minusDays(d - 1);

        Map<LocalDate, Integer> byDate = new HashMap<>();
        for (KeywordStat s : keywordStatRepository.findByKeywordAndStatDateBetween(kw, start, today)) {
            byDate.put(s.getStatDate(), s.getCount());
        }
        List<TrendPoint> points = new ArrayList<>();
        for (int i = 0; i < d; i++) {
            LocalDate day = start.plusDays(i);
            points.add(new TrendPoint(day.toString(), byDate.getOrDefault(day, 0)));
        }
        return points;
    }

    private Map<String, Integer> sumBetween(LocalDate start, LocalDate end) {
        Map<String, Integer> sum = new HashMap<>();
        for (KeywordStat s : keywordStatRepository.findByStatDateBetween(start, end)) {
            sum.merge(s.getKeyword(), s.getCount(), Integer::sum);
        }
        return sum;
    }

    public static String normalize(String keyword) {
        return keyword == null ? "" : keyword.trim().toLowerCase(Locale.ROOT);
    }

    private static int clampDays(int days) {
        return Math.min(Math.max(days, 1), 30);
    }
}
