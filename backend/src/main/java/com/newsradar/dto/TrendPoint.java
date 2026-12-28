package com.newsradar.dto;

/** 趋势图的一个点：某天出现次数 */
public record TrendPoint(String date, int count) {
}
