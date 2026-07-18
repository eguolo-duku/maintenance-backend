package com.eguolo.maintenance.dto.response;

import com.eguolo.maintenance.entity.Assignment;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data @Builder
public class AssignmentResponse {
    private Long id;
    private ServiceRequestResponse request;
    private UserResponse officer;
    private UserResponse assignedBy;
    private LocalDateTime assignedAt;
    private String notes;

    public static AssignmentResponse from(Assignment a) {
        return AssignmentResponse.builder()
                .id(a.getId())
                .request(ServiceRequestResponse.from(a.getRequest()))
                .officer(UserResponse.from(a.getOfficer()))
                .assignedBy(UserResponse.from(a.getAssignedBy()))
                .assignedAt(a.getAssignedAt())
                .notes(a.getNotes())
                .build();
    }
}
