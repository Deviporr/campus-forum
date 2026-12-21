package com.campus.forum.service;

import com.campus.forum.dto.CategoryDTO;
import com.campus.forum.dto.CategoryRequest;
import com.campus.forum.exception.BusinessException;
import com.campus.forum.exception.ErrorCode;
import com.campus.forum.model.Category;
import com.campus.forum.repository.CategoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 板块服务
 */
@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    public List<CategoryDTO> list() {
        return categoryRepository.findAllByOrderBySortOrderAsc().stream()
                .map(CategoryDTO::from)
                .toList();
    }

    @Transactional
    public CategoryDTO create(CategoryRequest req) {
        if (categoryRepository.existsByName(req.name())) {
            throw new BusinessException(ErrorCode.CONFLICT, "板块名称已存在");
        }
        Category c = new Category();
        c.setName(req.name());
        c.setDescription(req.description());
        c.setSortOrder(req.sortOrder() == null ? 0 : req.sortOrder());
        return CategoryDTO.from(categoryRepository.save(c));
    }

    @Transactional
    public CategoryDTO update(Long id, CategoryRequest req) {
        Category c = categoryRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "板块不存在"));
        if (categoryRepository.existsByNameAndIdNot(req.name(), id)) {
            throw new BusinessException(ErrorCode.CONFLICT, "板块名称已存在");
        }
        c.setName(req.name());
        c.setDescription(req.description());
        if (req.sortOrder() != null) {
            c.setSortOrder(req.sortOrder());
        }
        return CategoryDTO.from(categoryRepository.save(c));
    }

    @Transactional
    public void delete(Long id) {
        Category c = categoryRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "板块不存在"));
        categoryRepository.delete(c);
    }
}
