package com.newsradar.service;

import com.newsradar.dto.ArticleVO;
import com.newsradar.exception.BusinessException;
import com.newsradar.model.Article;
import com.newsradar.model.Favorite;
import com.newsradar.model.Source;
import com.newsradar.repository.ArticleRepository;
import com.newsradar.repository.FavoriteRepository;
import com.newsradar.repository.SourceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/** 收藏：收藏 / 取消收藏 / 我的收藏列表 */
@Service
public class FavoriteService {

    private final FavoriteRepository favoriteRepository;
    private final ArticleRepository articleRepository;
    private final SourceRepository sourceRepository;
    private final ArticleService articleService;

    public FavoriteService(FavoriteRepository favoriteRepository, ArticleRepository articleRepository,
                           SourceRepository sourceRepository, ArticleService articleService) {
        this.favoriteRepository = favoriteRepository;
        this.articleRepository = articleRepository;
        this.sourceRepository = sourceRepository;
        this.articleService = articleService;
    }

    public List<ArticleVO> list(Long userId) {
        List<Long> ids = favoriteRepository.findByUserIdOrderByCreatedAtDesc(userId).stream()
                .map(Favorite::getArticleId).toList();
        if (ids.isEmpty()) return List.of();
        Map<Long, Article> articleMap = articleRepository.findAllById(ids).stream()
                .collect(Collectors.toMap(Article::getId, a -> a));
        Map<Long, String> sourceNames = sourceRepository.findAll().stream()
                .collect(Collectors.toMap(Source::getId, Source::getName));
        return ids.stream().map(articleMap::get).filter(Objects::nonNull)
                .map(a -> articleService.toVO(a, sourceNames)).toList();
    }

    @Transactional
    public void add(Long userId, Long articleId) {
        if (!articleRepository.existsById(articleId)) {
            throw new BusinessException(404, "资讯不存在");
        }
        if (favoriteRepository.existsByUserIdAndArticleId(userId, articleId)) {
            throw new BusinessException(409, "已经收藏过了");
        }
        Favorite f = new Favorite();
        f.setUserId(userId);
        f.setArticleId(articleId);
        favoriteRepository.save(f);
    }

    @Transactional
    public void remove(Long userId, Long articleId) {
        Favorite f = favoriteRepository.findByUserIdAndArticleId(userId, articleId)
                .orElseThrow(() -> new BusinessException(404, "还没有收藏这条资讯"));
        favoriteRepository.delete(f);
    }
}
