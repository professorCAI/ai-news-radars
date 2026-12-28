package com.newsradar.controller;

import com.newsradar.common.ApiResponse;
import com.newsradar.dto.ArticleVO;
import com.newsradar.model.User;
import com.newsradar.service.AuthService;
import com.newsradar.service.FavoriteService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** 我的收藏（需要登录） */
@RestController
@RequestMapping("/api/favorites")
public class FavoriteController {

    private final FavoriteService favoriteService;
    private final AuthService authService;

    public FavoriteController(FavoriteService favoriteService, AuthService authService) {
        this.favoriteService = favoriteService;
        this.authService = authService;
    }

    @GetMapping
    public ApiResponse<List<ArticleVO>> list(Authentication authentication) {
        User user = authService.requireUser(authentication.getName());
        return ApiResponse.ok(favoriteService.list(user.getId()));
    }

    @PostMapping("/{articleId}")
    public ApiResponse<Void> add(@PathVariable Long articleId, Authentication authentication) {
        User user = authService.requireUser(authentication.getName());
        favoriteService.add(user.getId(), articleId);
        return ApiResponse.ok();
    }

    @DeleteMapping("/{articleId}")
    public ApiResponse<Void> remove(@PathVariable Long articleId, Authentication authentication) {
        User user = authService.requireUser(authentication.getName());
        favoriteService.remove(user.getId(), articleId);
        return ApiResponse.ok();
    }
}
