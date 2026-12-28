package com.newsradar.controller;

import com.newsradar.common.ApiResponse;
import com.newsradar.dto.SourceRequest;
import com.newsradar.model.Source;
import com.newsradar.service.SourceService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** 管理端：资讯源管理（需要 ADMIN，/api/admin/** 已在 SecurityConfig 里统一拦了） */
@RestController
@RequestMapping("/api/admin/sources")
public class AdminSourceController {

    private final SourceService sourceService;

    public AdminSourceController(SourceService sourceService) {
        this.sourceService = sourceService;
    }

    @GetMapping
    public ApiResponse<List<Source>> list() {
        return ApiResponse.ok(sourceService.list());
    }

    @PostMapping
    public ApiResponse<Source> create(@Valid @RequestBody SourceRequest req) {
        return ApiResponse.ok(sourceService.create(req));
    }

    @PutMapping("/{id}")
    public ApiResponse<Source> update(@PathVariable Long id, @Valid @RequestBody SourceRequest req) {
        return ApiResponse.ok(sourceService.update(id, req));
    }
}
