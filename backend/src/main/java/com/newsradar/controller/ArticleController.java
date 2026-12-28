package com.newsradar.controller;

import com.newsradar.common.ApiResponse;
import com.newsradar.dto.ArticleVO;
import com.newsradar.dto.PageResult;
import com.newsradar.service.ArticleService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** 资讯：列表（搜索 / 筛选 / 分页）+ 详情（公开接口，不用登录） */
@RestController
@RequestMapping("/api/articles")
public class ArticleController {

    private final ArticleService articleService;

    public ArticleController(ArticleService articleService) {
        this.articleService = articleService;
    }

    @GetMapping
    public ApiResponse<PageResult<ArticleVO>> list(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Long sourceId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ApiResponse.ok(articleService.list(keyword, category, sourceId, page, size));
    }

    @GetMapping("/{id}")
    public ApiResponse<ArticleVO> detail(@PathVariable Long id) {
        return ApiResponse.ok(articleService.detail(id));
    }
}
