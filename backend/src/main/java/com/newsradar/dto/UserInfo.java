package com.newsradar.dto;

import com.newsradar.model.User;

/** 返回给前端的用户信息（不含密码） */
public class UserInfo {

    private Long id;
    private String username;
    private String nickname;
    private String role;

    public static UserInfo from(User user) {
        UserInfo info = new UserInfo();
        info.setId(user.getId());
        info.setUsername(user.getUsername());
        info.setNickname(user.getNickname());
        info.setRole(user.getRole());
        return info;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getNickname() { return nickname; }
    public void setNickname(String nickname) { this.nickname = nickname; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
}
