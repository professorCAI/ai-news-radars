package com.newsradar.controller;

import com.newsradar.common.ApiResponse;
import com.newsradar.dto.SubscriptionRequest;
import com.newsradar.model.Subscription;
import com.newsradar.model.User;
import com.newsradar.service.AuthService;
import com.newsradar.service.SubscriptionService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** 我的订阅关键词（需要登录） */
@RestController
@RequestMapping("/api/subscriptions")
public class SubscriptionController {

    private final SubscriptionService subscriptionService;
    private final AuthService authService;

    public SubscriptionController(SubscriptionService subscriptionService, AuthService authService) {
        this.subscriptionService = subscriptionService;
        this.authService = authService;
    }

    @GetMapping
    public ApiResponse<List<Subscription>> list(Authentication authentication) {
        User user = authService.requireUser(authentication.getName());
        return ApiResponse.ok(subscriptionService.list(user.getId()));
    }

    @PostMapping
    public ApiResponse<Subscription> add(@Valid @RequestBody SubscriptionRequest req, Authentication authentication) {
        User user = authService.requireUser(authentication.getName());
        return ApiResponse.ok(subscriptionService.add(user.getId(), req.getKeyword()));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> remove(@PathVariable Long id, Authentication authentication) {
        User user = authService.requireUser(authentication.getName());
        subscriptionService.remove(user.getId(), id);
        return ApiResponse.ok();
    }
}
