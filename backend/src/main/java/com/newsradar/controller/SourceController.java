package com.newsradar.controller;

import com.newsradar.common.ApiResponse;
import com.newsradar.dto.SourceOption;
import com.newsradar.repository.SourceRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** 公开接口：启用中的资讯源列表（前端筛选下拉用，不暴露 url 等管理字段） */
@RestController
@RequestMapping("/api/sources")
public class SourceController {

    private final SourceRepository sourceRepository;

    public SourceController(SourceRepository sourceRepository) {
        this.sourceRepository = sourceRepository;
    }

    @GetMapping
    public ApiResponse<List<SourceOption>> list() {
        return ApiResponse.ok(sourceRepository.findByEnabledTrue().stream()
                .map(s -> new SourceOption(s.getId(), s.getName(), s.getKind()))
                .toList());
    }
}
