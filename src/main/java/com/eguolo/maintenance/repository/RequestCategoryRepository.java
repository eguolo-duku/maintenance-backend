package com.eguolo.maintenance.repository;

import com.eguolo.maintenance.entity.RequestCategory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RequestCategoryRepository extends JpaRepository<RequestCategory, Long> {
    List<RequestCategory> findByActiveTrue();
    boolean existsByNameIgnoreCase(String name);
}
