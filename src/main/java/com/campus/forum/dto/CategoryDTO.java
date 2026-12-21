package com.campus.forum.dto;

import com.campus.forum.model.Category;

public record CategoryDTO(Long id, String name, String description, Integer sortOrder) {
    public static CategoryDTO from(Category c) {
        return new CategoryDTO(c.getId(), c.getName(), c.getDescription(), c.getSortOrder());
    }
}
