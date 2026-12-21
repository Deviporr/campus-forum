package com.campus.forum.controller;

import com.campus.forum.common.ApiResponse;
import com.campus.forum.dto.AuthResponse;
import com.campus.forum.dto.ChangePasswordRequest;
import com.campus.forum.dto.LoginRequest;
import com.campus.forum.dto.RegisterRequest;
import com.campus.forum.dto.UpdateProfileRequest;
import com.campus.forum.dto.UserInfoDTO;
import com.campus.forum.security.SecurityUtil;
import com.campus.forum.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 认证接口
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ApiResponse<Void> register(@Valid @RequestBody RegisterRequest req) {
        authService.register(req);
        return ApiResponse.ok();
    }

    @PostMapping("/login")
    public ApiResponse<AuthResponse> login(@Valid @RequestBody LoginRequest req) {
        return ApiResponse.ok(authService.login(req));
    }

    @GetMapping("/me")
    public ApiResponse<UserInfoDTO> me() {
        return ApiResponse.ok(authService.me(SecurityUtil.getCurrentUserId()));
    }

    @PutMapping("/me")
    public ApiResponse<UserInfoDTO> updateProfile(@Valid @RequestBody UpdateProfileRequest req) {
        return ApiResponse.ok(authService.updateProfile(SecurityUtil.getCurrentUserId(), req));
    }

    @PutMapping("/password")
    public ApiResponse<Void> changePassword(@Valid @RequestBody ChangePasswordRequest req) {
        authService.changePassword(SecurityUtil.getCurrentUserId(), req);
        return ApiResponse.ok();
    }
}
