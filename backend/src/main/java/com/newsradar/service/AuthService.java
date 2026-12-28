package com.newsradar.service;

import com.newsradar.dto.AuthResponse;
import com.newsradar.dto.LoginRequest;
import com.newsradar.dto.RegisterRequest;
import com.newsradar.dto.UserInfo;
import com.newsradar.exception.BusinessException;
import com.newsradar.model.User;
import com.newsradar.repository.UserRepository;
import com.newsradar.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 认证相关业务：注册、登录、当前用户 */
@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    /** 注册：用户名唯一；密码用 BCrypt 加密后存库；新用户默认 USER 角色、状态 1 */
    @Transactional
    public UserInfo register(RegisterRequest req) {
        String username = req.getUsername().trim();
        if (userRepository.existsByUsername(username)) {
            throw new BusinessException(409, "用户名已存在");
        }
        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(req.getPassword()));
        String nickname = req.getNickname() == null ? "" : req.getNickname().trim();
        user.setNickname(nickname.isEmpty() ? username : nickname);
        user.setRole("USER");
        user.setStatus(1);
        userRepository.save(user);
        return UserInfo.from(user);
    }

    /** 登录：校验用户名 + 密码 + 是否被禁用，通过后签发 JWT */
    public AuthResponse login(LoginRequest req) {
        User user = userRepository.findByUsername(req.getUsername().trim())
                .orElseThrow(() -> new BusinessException(401, "用户名或密码错误"));
        if (!passwordEncoder.matches(req.getPassword(), user.getPassword())) {
            throw new BusinessException(401, "用户名或密码错误");
        }
        if (user.getStatus() == null || user.getStatus() != 1) {
            throw new BusinessException(403, "账号已被禁用，请联系管理员");
        }
        String token = jwtService.generate(user.getUsername(), user.getRole());
        return new AuthResponse(token, UserInfo.from(user));
    }

    /** 当前登录用户信息（用户名来自 JWT） */
    public UserInfo me(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new BusinessException(401, "用户不存在或已被删除"));
        return UserInfo.from(user);
    }

    /** 按用户名取用户实体（给需要 userId 的业务用） */
    public User requireUser(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new BusinessException(401, "用户不存在或已被删除"));
    }
}
