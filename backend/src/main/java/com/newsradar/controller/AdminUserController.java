package com.newsradar.controller;

import com.newsradar.common.ApiResponse;
import com.newsradar.dto.AdminUserVO;
import com.newsradar.dto.PageResult;
import com.newsradar.dto.StatusRequest;
import com.newsradar.exception.BusinessException;
import com.newsradar.model.User;
import com.newsradar.repository.UserRepository;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** 管理端：用户列表 + 禁用 / 启用 */
@RestController
@RequestMapping("/api/admin/users")
public class AdminUserController {

    private final UserRepository userRepository;

    public AdminUserController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping
    public ApiResponse<PageResult<AdminUserVO>> list(@RequestParam(required = false) String keyword,
                                                     @RequestParam(defaultValue = "0") int page,
                                                     @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 50),
                Sort.by(Sort.Direction.DESC, "id"));
        Page<User> result;
        if (keyword == null || keyword.isBlank()) {
            result = userRepository.findAll(pageable);
        } else {
            String kw = keyword.trim();
            result = userRepository.findByUsernameContainingOrNicknameContaining(kw, kw, pageable);
        }
        return ApiResponse.ok(PageResult.of(result, AdminUserVO::from));
    }

    @PutMapping("/{id}/status")
    public ApiResponse<Void> changeStatus(@PathVariable Long id, @Valid @RequestBody StatusRequest req,
                                          Authentication authentication) {
        User target = userRepository.findById(id)
                .orElseThrow(() -> new BusinessException(404, "用户不存在"));
        if (target.getUsername().equals(authentication.getName())) {
            throw new BusinessException(400, "不能修改自己的状态");
        }
        if (req.getStatus() != 0 && req.getStatus() != 1) {
            throw new BusinessException(400, "status 只能是 0（禁用）或 1（正常）");
        }
        target.setStatus(req.getStatus());
        userRepository.save(target);
        return ApiResponse.ok();
    }
}
