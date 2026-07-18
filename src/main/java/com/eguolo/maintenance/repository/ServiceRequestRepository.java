package com.eguolo.maintenance.repository;

import com.eguolo.maintenance.entity.ServiceRequest;
import com.eguolo.maintenance.entity.RequestStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

public interface ServiceRequestRepository extends JpaRepository<ServiceRequest, Long>,
        JpaSpecificationExecutor<ServiceRequest> {

    Page<ServiceRequest> findBySubmitterId(Long submitterId, Pageable pageable);
    List<ServiceRequest> findByStatus(RequestStatus status);
}
