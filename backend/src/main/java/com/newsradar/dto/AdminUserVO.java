package com.newsradar.dto;

import com.newsradar.model.User;

import java.time.LocalDateTime;

/** 管理端用户列表用（带状态和注册时间） */
public record AdminUserVO(Long id, String username, String nickname, String role,
                          Integer status, LocalDateTime createdAt) {

    public static AdminUserVO from(User u) {
        return new AdminUserVO(u.getId(), u.getUsername(), u.getNickname(), u.getRole(), u.getStatus(), u.getCreatedAt());
    }
}
