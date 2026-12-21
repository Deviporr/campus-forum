package com.campus.forum.dto;

import com.campus.forum.model.User;

import java.time.LocalDateTime;

public record UserInfoDTO(
        Long id,
        String username,
        String nickname,
        String email,
        String role,
        boolean enabled,
        LocalDateTime createdAt
) {
    public static UserInfoDTO from(User u) {
        return new UserInfoDTO(
                u.getId(), u.getUsername(), u.getNickname(), u.getEmail(),
                u.getRole().name(), u.isEnabled(), u.getCreatedAt());
    }
}
