package com.campus.forum.dto;

import jakarta.validation.constraints.NotNull;

public record UserStatusRequest(@NotNull(message = "enabled 不能为空") Boolean enabled) {
}
