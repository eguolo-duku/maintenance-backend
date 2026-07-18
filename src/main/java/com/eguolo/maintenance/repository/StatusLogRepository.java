package com.eguolo.maintenance.repository;

import com.eguolo.maintenance.entity.StatusLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StatusLogRepository extends JpaRepository<StatusLog, Long> {
    List<StatusLog> findByRequestIdOrderByChangedAtDesc(Long requestId);
}
