package com.campus.forum.dto;

import com.campus.forum.model.Comment;

import java.time.LocalDateTime;

public record CommentDTO(
        Long id,
        Long postId,
        Long authorId,
        String authorNickname,
        String content,
        boolean editable,
        LocalDateTime createdAt
) {
    public static CommentDTO from(Comment c, String authorNickname, boolean editable) {
        return new CommentDTO(c.getId(), c.getPostId(), c.getAuthorId(),
                authorNickname, c.getContent(), editable, c.getCreatedAt());
    }
}
