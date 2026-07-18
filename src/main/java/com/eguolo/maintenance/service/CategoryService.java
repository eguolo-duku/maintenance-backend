package com.eguolo.maintenance.service;

import com.eguolo.maintenance.dto.request.CategoryCreateDto;
import com.eguolo.maintenance.dto.response.CategoryResponse;
import com.eguolo.maintenance.entity.RequestCategory;
import com.eguolo.maintenance.exception.BadRequestException;
import com.eguolo.maintenance.exception.ResourceNotFoundException;
import com.eguolo.maintenance.repository.RequestCategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final RequestCategoryRepository categoryRepository;

    @Transactional(readOnly = true)
    public List<CategoryResponse> listActive() {
        return categoryRepository.findByActiveTrue()
                .stream().map(CategoryResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<CategoryResponse> listAll() {
        return categoryRepository.findAll()
                .stream().map(CategoryResponse::from).toList();
    }

    @Transactional
    public CategoryResponse create(CategoryCreateDto dto) {
        if (categoryRepository.existsByNameIgnoreCase(dto.getName())) {
            throw new BadRequestException("A category with that name already exists");
        }
        RequestCategory category = RequestCategory.builder()
                .name(dto.getName())
                .description(dto.getDescription())
                .build();
        return CategoryResponse.from(categoryRepository.save(category));
    }

    @Transactional
    public CategoryResponse toggleActive(Long id, boolean active) {
        RequestCategory category = findById(id);
        category.setActive(active);
        return CategoryResponse.from(categoryRepository.save(category));
    }

    private RequestCategory findById(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category", id));
    }
}
