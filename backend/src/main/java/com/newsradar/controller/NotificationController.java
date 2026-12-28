package com.newsradar.controller;

import com.newsradar.common.ApiResponse;
import com.newsradar.model.Notification;
import com.newsradar.model.User;
import com.newsradar.service.AuthService;
import com.newsradar.service.NotificationService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** 站内通知（规则哨兵命中产生，需要登录） */
@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;
    private final AuthService authService;

    public NotificationController(NotificationService notificationService, AuthService authService) {
        this.notificationService = notificationService;
        this.authService = authService;
    }

    @GetMapping
    public ApiResponse<List<Notification>> list(Authentication authentication) {
        User user = authService.requireUser(authentication.getName());
        return ApiResponse.ok(notificationService.list(user.getId()));
    }

    @GetMapping("/unread-count")
    public ApiResponse<Long> unreadCount(Authentication authentication) {
        User user = authService.requireUser(authentication.getName());
        return ApiResponse.ok(notificationService.unreadCount(user.getId()));
    }

    @PutMapping("/{id}/read")
    public ApiResponse<Void> markRead(@PathVariable Long id, Authentication authentication) {
        User user = authService.requireUser(authentication.getName());
        notificationService.markRead(user.getId(), id);
        return ApiResponse.ok();
    }

    @PutMapping("/read-all")
    public ApiResponse<Void> markAllRead(Authentication authentication) {
        User user = authService.requireUser(authentication.getName());
        notificationService.markAllRead(user.getId());
        return ApiResponse.ok();
    }
}
