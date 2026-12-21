package com.campus.forum.controller;

import com.campus.forum.common.ApiResponse;
import com.campus.forum.dto.CommentDTO;
import com.campus.forum.dto.CommentRequest;
import com.campus.forum.dto.LikeResult;
import com.campus.forum.dto.PageResponse;
import com.campus.forum.dto.PostCreateRequest;
import com.campus.forum.dto.PostDTO;
import com.campus.forum.dto.PostSummaryDTO;
import com.campus.forum.security.SecurityUtil;
import com.campus.forum.service.CommentService;
import com.campus.forum.service.PostService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 帖子接口
 */
@RestController
@RequestMapping("/api/posts")
public class PostController {

    private final PostService postService;
    private final CommentService commentService;

    public PostController(PostService postService, CommentService commentService) {
        this.postService = postService;
        this.commentService = commentService;
    }

    @GetMapping
    public ApiResponse<PageResponse<PostSummaryDTO>> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "latest") String sort) {
        return ApiResponse.ok(postService.list(page, size, categoryId, keyword, sort,
                SecurityUtil.getCurrentUserIdOrNull()));
    }

    @GetMapping("/{id}")
    public ApiResponse<PostDTO> get(@PathVariable Long id) {
        return ApiResponse.ok(postService.get(id, SecurityUtil.getCurrentUserIdOrNull()));
    }

    @PostMapping
    public ApiResponse<PostDTO> create(@Valid @RequestBody PostCreateRequest req) {
        return ApiResponse.ok(postService.create(SecurityUtil.getCurrentUserId(), req));
    }

    @PutMapping("/{id}")
    public ApiResponse<PostDTO> update(@PathVariable Long id, @Valid @RequestBody PostCreateRequest req) {
        return ApiResponse.ok(postService.update(SecurityUtil.getCurrentUserId(), id, req));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        postService.delete(SecurityUtil.getCurrentUserId(), id);
        return ApiResponse.ok();
    }

    @PostMapping("/{id}/like")
    public ApiResponse<LikeResult> like(@PathVariable Long id) {
        return ApiResponse.ok(postService.toggleLike(SecurityUtil.getCurrentUserId(), id));
    }

    @GetMapping("/{id}/comments")
    public ApiResponse<List<CommentDTO>> comments(@PathVariable Long id) {
        return ApiResponse.ok(commentService.listByPost(id, SecurityUtil.getCurrentUserIdOrNull()));
    }

    @PostMapping("/{id}/comments")
    public ApiResponse<CommentDTO> addComment(@PathVariable Long id, @Valid @RequestBody CommentRequest req) {
        return ApiResponse.ok(commentService.add(SecurityUtil.getCurrentUserId(), id, req));
    }
}
