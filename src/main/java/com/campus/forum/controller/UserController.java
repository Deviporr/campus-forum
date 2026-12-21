package com.campus.forum.controller;

import com.campus.forum.common.ApiResponse;
import com.campus.forum.dto.PageResponse;
import com.campus.forum.dto.PostSummaryDTO;
import com.campus.forum.security.SecurityUtil;
import com.campus.forum.service.PostService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 当前用户接口
 */
@RestController
@RequestMapping("/api/me")
public class UserController {

    private final PostService postService;

    public UserController(PostService postService) {
        this.postService = postService;
    }

    @GetMapping("/posts")
    public ApiResponse<PageResponse<PostSummaryDTO>> myPosts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ApiResponse.ok(postService.myPosts(SecurityUtil.getCurrentUserId(), page, size));
    }
}
