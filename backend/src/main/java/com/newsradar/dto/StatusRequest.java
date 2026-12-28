package com.newsradar.dto;

import jakarta.validation.constraints.NotNull;

/** 管理端：禁用/启用用户（1 正常 0 禁用） */
public class StatusRequest {

    @NotNull(message = "status 不能为空")
    private Integer status;

    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }
}
