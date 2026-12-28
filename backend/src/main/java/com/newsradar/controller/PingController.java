package com.newsradar.controller;

import com.newsradar.common.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/** 连通性测试：浏览器打开 http://localhost:8080/api/ping 看到 pong 说明后端起来了 */
@RestController
public class PingController {

    @GetMapping("/api/ping")
    public ApiResponse<String> ping() {
        return ApiResponse.ok("pong");
    }
}
