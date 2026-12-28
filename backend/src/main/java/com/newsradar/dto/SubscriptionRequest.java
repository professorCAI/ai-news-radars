package com.newsradar.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** 新增订阅 */
public class SubscriptionRequest {

    @NotBlank(message = "关键词不能为空")
    @Size(max = 50, message = "关键词最多 50 个字符")
    private String keyword;

    public String getKeyword() { return keyword; }
    public void setKeyword(String keyword) { this.keyword = keyword; }
}
