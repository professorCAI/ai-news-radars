package com.newsradar.repository;

import com.newsradar.model.Article;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface ArticleRepository extends JpaRepository<Article, Long> {

    /** 抓取去重：链接是否已存在 */
    boolean existsByUrl(String url);

    /** 列表页组合查询：关键词（标题模糊）+ 分类 + 来源，三个条件都可为空 */
    @Query("""
            select a from Article a
            where (:keyword is null or lower(a.title) like lower(concat('%', :keyword, '%')))
              and (:category is null or a.category = :category)
              and (:sourceId is null or a.sourceId = :sourceId)
            """)
    Page<Article> search(@Param("keyword") String keyword,
                         @Param("category") String category,
                         @Param("sourceId") Long sourceId,
                         Pageable pageable);

    /** 热词统计用：某段时间内抓到的资讯 */
    List<Article> findByFetchedAtBetween(LocalDateTime start, LocalDateTime end);
}
