package com.campus.forum.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateProfileRequest(
        @NotBlank(message = "昵称不能为空")
        @Size(max = 30, message = "昵称最长 30 个字符")
        String nickname,

        @Email(message = "邮箱格式不正确")
        String email
) {
}
