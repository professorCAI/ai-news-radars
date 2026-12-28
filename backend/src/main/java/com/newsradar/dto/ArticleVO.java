package com.newsradar.dto;

import java.time.LocalDateTime;

/** 资讯列表/详情返回给前端的对象 */
public record ArticleVO(Long id, String title, String url, String summary, String category,
                        Long sourceId, String sourceName,
                        LocalDateTime publishedAt, LocalDateTime fetchedAt, Integer viewCount) {
}
