package com.campus.forum.dto;

import java.time.LocalDateTime;
import java.util.List;

public record PostDTO(
        Long id,
        String title,
        String content,
        List<String> images,
        Long categoryId,
        String categoryName,
        Long authorId,
        String authorNickname,
        Long likeCount,
        Long commentCount,
        Long viewCount,
        boolean liked,
        boolean editable,
        LocalDateTime createdAt
) {
}
