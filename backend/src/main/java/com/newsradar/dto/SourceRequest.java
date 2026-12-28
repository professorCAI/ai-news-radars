package com.newsradar.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Pattern;

/** 管理端新增/修改资讯源 */
public class SourceRequest {

    @NotBlank(message = "名称不能为空")
    @Size(max = 100, message = "名称最多 100 个字符")
    private String name;

    @NotBlank(message = "类型不能为空")
    @Pattern(regexp = "RSS|GITHUB_API", message = "类型只能是 RSS 或 GITHUB_API")
    private String kind;

    @NotBlank(message = "地址不能为空")
    @Size(max = 500, message = "地址最多 500 个字符")
    private String url;

    private Boolean useProxy = false;

    private Boolean enabled = true;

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
}
