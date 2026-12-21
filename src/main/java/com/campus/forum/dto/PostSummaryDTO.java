package com.campus.forum.dto;

import java.time.LocalDateTime;

public record PostSummaryDTO(
        Long id,
        String title,
        String excerpt,
        String coverImage,
        Long categoryId,
        String categoryName,
        Long authorId,
        String authorNickname,
        Long likeCount,
        Long commentCount,
        Long viewCount,
        boolean liked,
        LocalDateTime createdAt
) {
}
