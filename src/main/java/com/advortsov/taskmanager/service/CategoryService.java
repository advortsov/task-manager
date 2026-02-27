package com.advortsov.taskmanager.service;

import com.advortsov.taskmanager.dto.CategoryDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface CategoryService {
    CategoryDto createCategory(CategoryDto categoryDto);

    CategoryDto updateCategory(Long id, CategoryDto categoryDto);

    CategoryDto getCategoryById(Long id);

    Page<CategoryDto> getAllCategories(Pageable pageable);

    void deleteCategory(Long id);
}