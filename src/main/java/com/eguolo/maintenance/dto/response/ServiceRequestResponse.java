package com.eguolo.maintenance.dto.response;

import com.eguolo.maintenance.entity.*;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data @Builder
public class ServiceRequestResponse {
    private Long id;
    private String title;
    private String description;
    private String categoryName;
    private Long categoryId;
    private String location;
    private RequestStatus status;
    private RequestPriority priority;
    private UserResponse submitter;
    private String evidenceUrl;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static ServiceRequestResponse from(ServiceRequest sr) {
        return ServiceRequestResponse.builder()
                .id(sr.getId())
                .title(sr.getTitle())
                .description(sr.getDescription())
                .categoryName(sr.getCategory().getName())
                .categoryId(sr.getCategory().getId())
                .location(sr.getLocation())
                .status(sr.getStatus())
                .priority(sr.getPriority())
                .submitter(UserResponse.from(sr.getSubmitter()))
                .evidenceUrl(sr.getEvidenceUrl())
                .createdAt(sr.getCreatedAt())
                .updatedAt(sr.getUpdatedAt())
                .build();
    }
}
