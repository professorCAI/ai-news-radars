package com.newsradar.dto;

/** 一次抓取的汇总结果 */
public record FetchSummary(int sources, int success, int failed, int newArticles) {
}
