package com.newsradar.dto;

/** 热词榜一项：近 days 天出现次数、上一个周期次数、环比增长率（%） */
public record HotWordVO(String keyword, int count, int prevCount, Integer growth) {
}
