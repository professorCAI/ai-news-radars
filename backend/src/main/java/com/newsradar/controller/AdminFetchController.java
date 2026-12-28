package com.newsradar.controller;

import com.newsradar.common.ApiResponse;
import com.newsradar.dto.FetchSummary;
import com.newsradar.dto.PageResult;
import com.newsradar.exception.BusinessException;
import com.newsradar.model.FetchLog;
import com.newsradar.model.Source;
import com.newsradar.repository.FetchLogRepository;
import com.newsradar.repository.SourceRepository;
import com.newsradar.service.FetchService;
import com.newsradar.service.KeywordStatService;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

/** 管理端：手动触发抓取 + 抓取记录 */
@RestController
@RequestMapping("/api/admin/fetch")
public class AdminFetchController {

    private final FetchService fetchService;
    private final SourceRepository sourceRepository;
    private final FetchLogRepository fetchLogRepository;
    private final KeywordStatService keywordStatService;

    public AdminFetchController(FetchService fetchService, SourceRepository sourceRepository,
                               FetchLogRepository fetchLogRepository, KeywordStatService keywordStatService) {
        this.fetchService = fetchService;
        this.sourceRepository = sourceRepository;
        this.fetchLogRepository = fetchLogRepository;
        this.keywordStatService = keywordStatService;
    }

    /**
     * 手动触发抓取：不传 sourceId 抓全部启用的源；传了只抓那一个源
     * 返回：抓全部 → FetchSummary；单个源 → 那条 FetchLog
     */
    @PostMapping("/run")
    public ApiResponse<Object> run(@RequestParam(required = false) Long sourceId) {
        if (sourceId != null) {
            Source source = sourceRepository.findById(sourceId)
                    .orElseThrow(() -> new BusinessException(404, "资讯源不存在"));
            FetchLog log = fetchService.fetchOne(source);
            keywordStatService.aggregate(LocalDate.now());
            return ApiResponse.ok(log);
        }
        FetchSummary summary = fetchService.fetchAll();
        return ApiResponse.ok(summary);
    }

    @GetMapping("/logs")
    public ApiResponse<PageResult<FetchLog>> logs(@RequestParam(defaultValue = "0") int page,
                                                  @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 100),
                Sort.by(Sort.Direction.DESC, "startedAt", "id"));
        return ApiResponse.ok(PageResult.of(fetchLogRepository.findAll(pageable), f -> f));
    }
}
