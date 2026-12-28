package com.newsradar.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

/** 资讯源表（对应 ER 图 source） */
@Entity
@Table(name = "source")
public class Source {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    /** RSS / GITHUB_API */
    @Column(nullable = false, length = 20)
    private String kind;

    @Column(nullable = false, length = 500)
    private String url;

    /** 1 表示这个源要走代理（例如 GitHub），0 直连（国内 RSS 源） */
    @Column(name = "use_proxy")
    private Boolean useProxy = false;

    /** 是否启用：停用的源不参与定时抓取 */
    private Boolean enabled = true;

    @Column(name = "last_fetch_at")
    private LocalDateTime lastFetchAt;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
        if (useProxy == null) {
            useProxy = false;
        }
        if (enabled == null) {
            enabled = true;
        }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getKind() { return kind; }
    public void setKind(String kind) { this.kind = kind; }

    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }

    public Boolean getUseProxy() { return useProxy; }
    public void setUseProxy(Boolean useProxy) { this.useProxy = useProxy; }

    public Boolean getEnabled() { return enabled; }
    public void setEnabled(Boolean enabled) { this.enabled = enabled; }

    public LocalDateTime getLastFetchAt() { return lastFetchAt; }
    public void setLastFetchAt(LocalDateTime lastFetchAt) { this.lastFetchAt = lastFetchAt; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
