package com.newsradar.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.LocalDate;

/** 热词统计表（v0.2 新增）：某一天某个关键词在资讯标题里出现了多少次 */
@Entity
@Table(name = "keyword_stat",
        uniqueConstraints = @UniqueConstraint(name = "uk_kwstat_date_keyword", columnNames = {"stat_date", "keyword"}))
public class KeywordStat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "stat_date", nullable = false)
    private LocalDate statDate;

    @Column(nullable = false, length = 50)
    private String keyword;

    @Column(nullable = false)
    private Integer count;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public LocalDate getStatDate() { return statDate; }
    public void setStatDate(LocalDate statDate) { this.statDate = statDate; }

    public String getKeyword() { return keyword; }
    public void setKeyword(String keyword) { this.keyword = keyword; }

    public Integer getCount() { return count; }
    public void setCount(Integer count) { this.count = count; }
}
