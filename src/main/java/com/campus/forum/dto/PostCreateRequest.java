package com.campus.forum.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record PostCreateRequest(
        @NotBlank(message = "标题不能为空")
        @Size(max = 100, message = "标题最长 100 个字符")
        String title,

        @NotBlank(message = "内容不能为空")
        String content,

        @NotNull(message = "请选择板块")
        Long categoryId,

        List<String> images
) {
}
