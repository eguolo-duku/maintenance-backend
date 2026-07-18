package com.eguolo.maintenance.dto.response;

import com.eguolo.maintenance.entity.RequestCategory;
import lombok.Builder;
import lombok.Data;

@Data @Builder
public class CategoryResponse {
    private Long id;
    private String name;
    private String description;
    private boolean active;

    public static CategoryResponse from(RequestCategory category) {
        return CategoryResponse.builder()
                .id(category.getId())
                .name(category.getName())
                .description(category.getDescription())
                .active(category.isActive())
                .build();
    }
}
