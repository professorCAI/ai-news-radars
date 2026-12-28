package com.newsradar.controller;

import com.newsradar.common.ApiResponse;
import com.newsradar.dto.RuleRequest;
import com.newsradar.model.Rule;
import com.newsradar.model.User;
import com.newsradar.service.AuthService;
import com.newsradar.service.RuleService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** 规则哨兵：我的规则 CRUD（需要登录） */
@RestController
@RequestMapping("/api/rules")
public class RuleController {

    private final RuleService ruleService;
    private final AuthService authService;

    public RuleController(RuleService ruleService, AuthService authService) {
        this.ruleService = ruleService;
        this.authService = authService;
    }

    @GetMapping
    public ApiResponse<List<Rule>> list(Authentication authentication) {
        User user = authService.requireUser(authentication.getName());
        return ApiResponse.ok(ruleService.list(user.getId()));
    }

    @PostMapping
    public ApiResponse<Rule> create(@Valid @RequestBody RuleRequest req, Authentication authentication) {
        User user = authService.requireUser(authentication.getName());
        return ApiResponse.ok(ruleService.create(user.getId(), req));
    }

    @PutMapping("/{id}")
    public ApiResponse<Rule> update(@PathVariable Long id, @Valid @RequestBody RuleRequest req,
                                    Authentication authentication) {
        User user = authService.requireUser(authentication.getName());
        return ApiResponse.ok(ruleService.update(user.getId(), id, req));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id, Authentication authentication) {
        User user = authService.requireUser(authentication.getName());
        ruleService.delete(user.getId(), id);
        return ApiResponse.ok();
    }
}
