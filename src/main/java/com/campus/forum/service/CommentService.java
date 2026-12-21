package com.campus.forum.service;

import com.campus.forum.dto.CommentDTO;
import com.campus.forum.dto.CommentRequest;
import com.campus.forum.exception.BusinessException;
import com.campus.forum.exception.ErrorCode;
import com.campus.forum.model.Comment;
import com.campus.forum.model.Post;
import com.campus.forum.model.User;
import com.campus.forum.repository.CommentRepository;
import com.campus.forum.repository.PostRepository;
import com.campus.forum.repository.UserRepository;
import com.campus.forum.security.SecurityUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 评论服务
 */
@Service
public class CommentService {

    private final CommentRepository commentRepository;
    private final PostRepository postRepository;
    private final UserRepository userRepository;

    public CommentService(CommentRepository commentRepository, PostRepository postRepository,
                          UserRepository userRepository) {
        this.commentRepository = commentRepository;
        this.postRepository = postRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public List<CommentDTO> listByPost(Long postId, Long currentUserId) {
        return commentRepository.findByPostIdOrderByCreatedAtAsc(postId).stream()
                .map(c -> toDTO(c, currentUserId))
                .toList();
    }

    @Transactional
    public CommentDTO add(Long userId, Long postId, CommentRequest req) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "帖子不存在"));
        Comment c = new Comment();
        c.setPostId(postId);
        c.setAuthorId(userId);
        c.setContent(req.content());
        c = commentRepository.save(c);
        post.setCommentCount(post.getCommentCount() + 1);
        postRepository.save(post);
        return toDTO(c, userId);
    }

    @Transactional
    public void delete(Long userId, Long commentId) {
        Comment c = commentRepository.findById(commentId)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "评论不存在"));
        if (!c.getAuthorId().equals(userId) && !SecurityUtil.isAdmin()) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "无权删除该评论");
        }
        commentRepository.delete(c);
        postRepository.findById(c.getPostId()).ifPresent(post -> {
            post.setCommentCount(Math.max(0, post.getCommentCount() - 1));
            postRepository.save(post);
        });
    }

    private CommentDTO toDTO(Comment c, Long currentUserId) {
        User author = userRepository.findById(c.getAuthorId()).orElse(null);
        boolean editable = currentUserId != null
                && (c.getAuthorId().equals(currentUserId) || SecurityUtil.isAdmin());
        return CommentDTO.from(c, author == null ? "已注销" : author.getNickname(), editable);
    }
}
