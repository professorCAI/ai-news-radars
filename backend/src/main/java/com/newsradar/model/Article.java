package com.newsradar.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.LocalDateTime;

/** 资讯表（对应 ER 图 article） */
@Entity
@Table(name = "article",
        uniqueConstraints = @UniqueConstraint(name = "uk_article_url", columnNames = "url"),
        indexes = {
                @Index(name = "idx_article_source", columnList = "source_id"),
                @Index(name = "idx_article_published", columnList = "published_at"),
                @Index(name = "idx_article_category", columnList = "category")
        })
public class Article {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 来源 source.id（这里直接存 id，不建 @ManyToOne 关联，简单清晰） */
    @Column(name = "source_id")
    private Long sourceId;

    @Column(nullable = false, length = 300)
    private String title;

    /** 原文链接，唯一约束用于抓取去重 */
    @Column(nullable = false, length = 500)
    private String url;

    @Column(length = 1000)
    private String summary;

    /** 分类（标签），如 AI / 科技 / 开源 */
    @Column(length = 50)
    private String category;

    @Column(name = "published_at")
    private LocalDateTime publishedAt;

    @Column(name = "fetched_at")
    private LocalDateTime fetchedAt;

    @Column(name = "view_count")
    private Integer viewCount = 0;

    /** AI 摘要缓存（可空）；生成后写入，重复请求直接读缓存 */
    @Column(name = "ai_summary", columnDefinition = "TEXT")
    private String aiSummary;

    @Column(name = "ai_summary_at")
    private LocalDateTime aiSummaryAt;

    @PrePersist
    public void prePersist() {
        if (fetchedAt == null) {
            fetchedAt = LocalDateTime.now();
        }
        if (viewCount == null) {
            viewCount = 0;
        }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getSourceId() { return sourceId; }
    public void setSourceId(Long sourceId) { this.sourceId = sourceId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }

    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public LocalDateTime getPublishedAt() { return publishedAt; }
    public void setPublishedAt(LocalDateTime publishedAt) { this.publishedAt = publishedAt; }

    public LocalDateTime getFetchedAt() { return fetchedAt; }
    public void setFetchedAt(LocalDateTime fetchedAt) { this.fetchedAt = fetchedAt; }

    public Integer getViewCount() { return viewCount; }
    public void setViewCount(Integer viewCount) { this.viewCount = viewCount; }

    public String getAiSummary() { return aiSummary; }
    public void setAiSummary(String aiSummary) { this.aiSummary = aiSummary; }

    public LocalDateTime getAiSummaryAt() { return aiSummaryAt; }
    public void setAiSummaryAt(LocalDateTime aiSummaryAt) { this.aiSummaryAt = aiSummaryAt; }
}
