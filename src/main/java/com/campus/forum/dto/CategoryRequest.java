package com.campus.forum.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CategoryRequest(
        @NotBlank(message = "板块名称不能为空")
        @Size(max = 50, message = "板块名称最长 50 个字符")
        String name,

        @Size(max = 200, message = "板块描述最长 200 个字符")
        String description,

        Integer sortOrder
) {
}
