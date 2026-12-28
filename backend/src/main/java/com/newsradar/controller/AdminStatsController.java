package com.newsradar.controller;

import com.newsradar.common.ApiResponse;
import com.newsradar.service.KeywordStatService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

/** 管理端：手动重算今天的热词统计（演示用） */
@RestController
@RequestMapping("/api/admin/stats")
public class AdminStatsController {

    private final KeywordStatService keywordStatService;

    public AdminStatsController(KeywordStatService keywordStatService) {
        this.keywordStatService = keywordStatService;
    }

    @PostMapping("/recompute")
    public ApiResponse<Integer> recompute() {
        return ApiResponse.ok(keywordStatService.aggregate(LocalDate.now()));
    }
}
