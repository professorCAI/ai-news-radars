package com.newsradar.service;

import com.newsradar.dto.ArticleVO;
import com.newsradar.dto.PageResult;
import com.newsradar.exception.BusinessException;
import com.newsradar.model.Article;
import com.newsradar.model.Source;
import com.newsradar.repository.ArticleRepository;
import com.newsradar.repository.SourceRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.stream.Collectors;

/** 资讯浏览：列表（搜索 / 筛选 / 分页）、详情（浏览量 +1） */
@Service
public class ArticleService {

    private final ArticleRepository articleRepository;
    private final SourceRepository sourceRepository;

    public ArticleService(ArticleRepository articleRepository, SourceRepository sourceRepository) {
        this.articleRepository = articleRepository;
        this.sourceRepository = sourceRepository;
    }

    public PageResult<ArticleVO> list(String keyword, String category, Long sourceId, int page, int size) {
        String kw = trimToNull(keyword);
        String cat = trimToNull(category);
        int p = Math.max(page, 0);
        int s = Math.min(Math.max(size, 1), 50);
        Pageable pageable = PageRequest.of(p, s, Sort.by(Sort.Order.desc("publishedAt"), Sort.Order.desc("id")));
        Page<Article> result = articleRepository.search(kw, cat, sourceId, pageable);
        Map<Long, String> sourceNames = sourceRepository.findAll().stream()
                .collect(Collectors.toMap(Source::getId, Source::getName));
        return PageResult.of(result, a -> toVO(a, sourceNames));
    }

    /** 详情：浏览量 +1 */
    @Transactional
    public ArticleVO detail(Long id) {
        Article a = articleRepository.findById(id).orElseThrow(() -> new BusinessException(404, "资讯不存在"));
        a.setViewCount((a.getViewCount() == null ? 0 : a.getViewCount()) + 1);
        articleRepository.save(a);
        String sourceName = a.getSourceId() == null ? null
                : sourceRepository.findById(a.getSourceId()).map(Source::getName).orElse(null);
        return new ArticleVO(a.getId(), a.getTitle(), a.getUrl(), a.getSummary(), a.getCategory(),
                a.getSourceId(), sourceName, a.getPublishedAt(), a.getFetchedAt(), a.getViewCount());
    }

    public ArticleVO toVO(Article a, Map<Long, String> sourceNames) {
        String sourceName = a.getSourceId() == null ? null : sourceNames.get(a.getSourceId());
        return new ArticleVO(a.getId(), a.getTitle(), a.getUrl(), a.getSummary(), a.getCategory(),
                a.getSourceId(), sourceName, a.getPublishedAt(), a.getFetchedAt(), a.getViewCount());
    }

    public static String trimToNull(String s) {
        if (s == null) return null;
        String t = s.trim();
        return t.isEmpty() ? null : t;
    }
}
