package com.newsradar.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** 新增/修改规则哨兵 */
public class RuleRequest {

    @NotBlank(message = "规则名称不能为空")
    @Size(max = 50, message = "规则名称最多 50 个字符")
    private String name;

    @Size(max = 50, message = "关键词最多 50 个字符")
    private String keyword;

    private Long sourceId;

    @Size(max = 50, message = "分类最多 50 个字符")
    private String category;

    private Boolean autoFavorite = false;

    private Boolean notify = true;

    private Boolean enabled = true;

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
}
