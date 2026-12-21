package com.campus.forum.dto;

import org.springframework.data.domain.Page;

import java.util.List;

/**
 * 分页响应结构
 */
public record PageResponse<T>(List<T> content, long total, int page, int size, int totalPages) {

    public static <T> PageResponse<T> of(Page<?> p, List<T> content) {
        return new PageResponse<>(content, p.getTotalElements(), p.getNumber(), p.getSize(), p.getTotalPages());
    }
}
