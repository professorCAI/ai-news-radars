package com.newsradar.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

/** 规则哨兵（v0.2 新增）：用户配置「关键词 / 来源 / 分类」条件，抓取命中时自动收藏 / 发通知 */
@Entity
@Table(name = "rule")
public class Rule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(nullable = false, length = 50)
    private String name;

    /** 条件一：标题包含该关键词（可空） */
    @Column(length = 50)
    private String keyword;

    /** 条件二：来源 source.id（可空） */
    @Column(name = "source_id")
    private Long sourceId;

    /** 条件三：分类（可空） */
    @Column(length = 50)
    private String category;

    /** 命中后：自动收藏 */
    @Column(name = "auto_favorite")
    private Boolean autoFavorite = false;

    /** 命中后：发站内通知 */
    private Boolean notify = true;

    private Boolean enabled = true;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() {
        if (createdAt == null) createdAt = LocalDateTime.now();
        if (autoFavorite == null) autoFavorite = false;
        if (notify == null) notify = true;
        if (enabled == null) enabled = true;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getKeyword() { return keyword; }
    public void setKeyword(String keyword) { this.keyword = keyword; }

    public Long getSourceId() { return sourceId; }
    public void setSourceId(Long sourceId) { this.sourceId = sourceId; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public Boolean getAutoFavorite() { return autoFavorite; }
    public void setAutoFavorite(Boolean autoFavorite) { this.autoFavorite = autoFavorite; }

    public Boolean getNotify() { return notify; }
    public void setNotify(Boolean notify) { this.notify = notify; }

    public Boolean getEnabled() { return enabled; }
    public void setEnabled(Boolean enabled) { this.enabled = enabled; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
