package com.campus.forum.service;

import com.campus.forum.dto.PageResponse;
import com.campus.forum.dto.UserInfoDTO;
import com.campus.forum.exception.BusinessException;
import com.campus.forum.exception.ErrorCode;
import com.campus.forum.model.Comment;
import com.campus.forum.model.Post;
import com.campus.forum.model.PostLike;
import com.campus.forum.model.Role;
import com.campus.forum.model.User;
import com.campus.forum.repository.CommentRepository;
import com.campus.forum.repository.PostLikeRepository;
import com.campus.forum.repository.PostRepository;
import com.campus.forum.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 管理员服务：用户管理
 */
@Service
public class AdminService {

    private final UserRepository userRepository;
    private final PostRepository postRepository;
    private final CommentRepository commentRepository;
    private final PostLikeRepository postLikeRepository;

    public AdminService(UserRepository userRepository, PostRepository postRepository,
                        CommentRepository commentRepository, PostLikeRepository postLikeRepository) {
        this.userRepository = userRepository;
        this.postRepository = postRepository;
        this.commentRepository = commentRepository;
        this.postLikeRepository = postLikeRepository;
    }

    @Transactional(readOnly = true)
    public PageResponse<UserInfoDTO> listUsers(int page, int size, String keyword) {
        Pageable pageable = PageRequest.of(Math.max(page, 0), clampSize(size),
                Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<User> users;
        if (keyword != null && !keyword.isBlank()) {
            users = userRepository.findByUsernameContainingIgnoreCaseOrNicknameContainingIgnoreCase(
                    keyword, keyword, pageable);
        } else {
            users = userRepository.findAll(pageable);
        }
        return PageResponse.of(users, users.getContent().stream().map(UserInfoDTO::from).toList());
    }

    @Transactional
    public UserInfoDTO setStatus(Long userId, boolean enabled) {
        User user = requireUser(userId);
        user.setEnabled(enabled);
        return UserInfoDTO.from(userRepository.save(user));
    }

    @Transactional
    public UserInfoDTO setRole(Long userId, String role) {
        User user = requireUser(userId);
        try {
            user.setRole(Role.valueOf(role.toUpperCase()));
        } catch (IllegalArgumentException e) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "非法的角色值");
        }
        return UserInfoDTO.from(userRepository.save(user));
    }

    @Transactional
    public void deleteUser(Long operatorId, Long userId) {
        if (operatorId.equals(userId)) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "不能删除自己");
        }
        User user = requireUser(userId);

        // 1. 删除该用户发布的帖子及其评论、点赞
        List<Post> posts = postRepository.findByAuthorId(userId);
        for (Post p : posts) {
            commentRepository.deleteByPostId(p.getId());
            postLikeRepository.deleteByPostId(p.getId());
        }
        postRepository.deleteAll(posts);

        // 2. 撤销该用户在他人帖子上的点赞
        List<PostLike> likes = postLikeRepository.findByUserId(userId);
        Map<Long, Long> likeCountByPost = likes.stream()
                .collect(Collectors.groupingBy(PostLike::getPostId, Collectors.counting()));
        likeCountByPost.forEach((postId, count) -> postRepository.findById(postId).ifPresent(p -> {
            p.setLikeCount(Math.max(0, p.getLikeCount() - count));
            postRepository.save(p);
        }));
        postLikeRepository.deleteByUserId(userId);

        // 3. 删除该用户在他人帖子下的评论
        List<Comment> comments = commentRepository.findByAuthorId(userId);
        Map<Long, Long> commentCountByPost = comments.stream()
                .collect(Collectors.groupingBy(Comment::getPostId, Collectors.counting()));
        commentCountByPost.forEach((postId, count) -> postRepository.findById(postId).ifPresent(p -> {
            p.setCommentCount(Math.max(0, p.getCommentCount() - count));
            postRepository.save(p);
        }));
        commentRepository.deleteByAuthorId(userId);

        userRepository.delete(user);
    }

    private User requireUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "用户不存在"));
    }

    private int clampSize(int size) {
        return Math.min(Math.max(size, 1), 50);
    }
}
