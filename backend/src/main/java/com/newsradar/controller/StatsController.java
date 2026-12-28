package com.newsradar.controller;

import com.newsradar.common.ApiResponse;
import com.newsradar.dto.HotWordVO;
import com.newsradar.dto.TrendPoint;
import com.newsradar.service.KeywordStatService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** 热词雷达（公开接口）：热词飙升榜 + 关键词趋势 */
@RestController
@RequestMapping("/api/stats")
public class StatsController {

    private final KeywordStatService keywordStatService;

    public StatsController(KeywordStatService keywordStatService) {
        this.keywordStatService = keywordStatService;
    }

    @GetMapping("/hot")
    public ApiResponse<List<HotWordVO>> hot(@RequestParam(defaultValue = "7") int days) {
        return ApiResponse.ok(keywordStatService.hot(days));
    }

    @GetMapping("/trend")
    public ApiResponse<List<TrendPoint>> trend(@RequestParam String keyword,
                                               @RequestParam(defaultValue = "7") int days) {
        return ApiResponse.ok(keywordStatService.trend(keyword, days));
    }
}
