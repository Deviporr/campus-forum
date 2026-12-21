package com.campus.forum.controller;

import com.campus.forum.common.ApiResponse;
import com.campus.forum.dto.PageResponse;
import com.campus.forum.dto.UserInfoDTO;
import com.campus.forum.dto.UserRoleRequest;
import com.campus.forum.dto.UserStatusRequest;
import com.campus.forum.security.SecurityUtil;
import com.campus.forum.service.AdminService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 管理端接口
 */
@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/users")
    public ApiResponse<PageResponse<UserInfoDTO>> users(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword) {
        return ApiResponse.ok(adminService.listUsers(page, size, keyword));
    }

    @PutMapping("/users/{id}/status")
    public ApiResponse<UserInfoDTO> setStatus(@PathVariable Long id, @Valid @RequestBody UserStatusRequest req) {
        return ApiResponse.ok(adminService.setStatus(id, req.enabled()));
    }

    @PutMapping("/users/{id}/role")
    public ApiResponse<UserInfoDTO> setRole(@PathVariable Long id, @Valid @RequestBody UserRoleRequest req) {
        return ApiResponse.ok(adminService.setRole(id, req.role()));
    }

    @DeleteMapping("/users/{id}")
    public ApiResponse<Void> deleteUser(@PathVariable Long id) {
        adminService.deleteUser(SecurityUtil.getCurrentUserId(), id);
        return ApiResponse.ok();
    }
}
