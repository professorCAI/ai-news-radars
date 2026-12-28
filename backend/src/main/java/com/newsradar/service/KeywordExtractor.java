package com.newsradar.service;

import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 热词提取（纯规则，不用大模型）：
 *  1) 英文按单词切：AI / GPT / Java ...（转小写，去停用词）
 *  2) 中文按词典命中：内置热词表 + 所有用户订阅的关键词
 * 课设够用；真实产品一般换成分词库（HanLP / jieba）。
 */
public final class KeywordExtractor {

    private KeywordExtractor() {
    }

    private static final Pattern EN_WORD = Pattern.compile("[A-Za-z][A-Za-z0-9+#.]{1,}");

    private static final Set<String> STOP = Set.of(
            "the", "and", "for", "with", "this", "that", "from", "your", "you", "are", "was", "not",
            "but", "have", "has", "will", "can", "all", "one", "new", "how", "why", "what", "who",
            "its", "they", "them", "then", "than", "over", "into", "more", "most", "out", "about",
            "after", "before", "when", "where", "which", "their", "there", "here", "also", "been",
            "were", "would", "could", "should", "does", "did", "doing", "use", "used", "using",
            "make", "made", "just", "like", "get", "got", "via", "per", "http", "https", "www",
            "com", "org", "html", "htm", "php", "asp", "two", "may", "his", "her", "she",
            "him", "our", "ours", "now", "own", "off", "too", "any");

    /** 内置中文热词表（可自行增删） */
    private static final List<String> BUILTIN = List.of(
            "人工智能", "大模型", "机器学习", "深度学习", "神经网络", "智能体", "多模态", "算力",
            "芯片", "半导体", "操作系统", "数据库", "云原生", "云计算", "开源", "程序员",
            "编程", "前端", "后端", "全栈", "框架", "算法", "架构", "微服务", "容器",
            "面试", "招聘", "实习", "校招", "应届", "考研", "论文", "融资", "财报",
            "上市", "收购", "发布", "更新", "漏洞", "安全", "黑客", "手机", "电脑",
            "硬件", "显卡", "游戏", "视频", "音乐", "设计", "效率", "工具", "插件",
            "教程", "指南", "技术", "产品", "数据");

    public static Map<String, Integer> extract(String text, Collection<String> extraKeywords) {
        Map<String, Integer> result = new HashMap<>();
        if (text == null || text.isEmpty()) {
            return result;
        }

        // 1) 英文单词
        Matcher m = EN_WORD.matcher(text);
        while (m.find()) {
            String w = m.group().toLowerCase(Locale.ROOT);
            if (w.length() < 2 || w.length() > 20) {
                continue;
            }
            if (STOP.contains(w)) {
                continue;
            }
            result.merge(w, 1, Integer::sum);
        }

        // 2) 中文词典命中（内置 + 用户订阅词）
        Set<String> dict = new LinkedHashSet<>(BUILTIN);
        if (extraKeywords != null) {
            for (String k : extraKeywords) {
                if (k == null) continue;
                String w = k.trim();
                if (w.length() < 2) continue;
                // 纯英文/数字的关键词交给上面的英文分词去统计，这里只收含中文的词，避免 "AI" 和 "ai" 各算一份
                boolean ascii = w.chars().allMatch(c -> c < 128);
                if (!ascii) dict.add(w);
            }
        }
        for (String w : dict) {
            int cnt = countOccurrences(text, w);
            if (cnt > 0) {
                result.merge(w, cnt, Integer::sum);
            }
        }
        return result;
    }

    private static int countOccurrences(String text, String word) {
        int count = 0;
        int idx = 0;
        while ((idx = text.indexOf(word, idx)) >= 0) {
            count++;
            idx += word.length();
        }
        return count;
    }
}
