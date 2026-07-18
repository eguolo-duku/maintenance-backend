package com.eguolo.maintenance.repository;

import com.eguolo.maintenance.entity.Assignment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AssignmentRepository extends JpaRepository<Assignment, Long> {
    Optional<Assignment> findByRequestId(Long requestId);
    Page<Assignment> findByOfficerId(Long officerId, Pageable pageable);
    boolean existsByRequestId(Long requestId);
}
