package com.newsradar.repository;

import com.newsradar.model.Favorite;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FavoriteRepository extends JpaRepository<Favorite, Long> {

    boolean existsByUserIdAndArticleId(Long userId, Long articleId);

    Optional<Favorite> findByUserIdAndArticleId(Long userId, Long articleId);

    List<Favorite> findByUserIdOrderByCreatedAtDesc(Long userId);
}
