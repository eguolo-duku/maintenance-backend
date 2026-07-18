package com.eguolo.maintenance.dto.response;

import com.eguolo.maintenance.entity.RequestStatus;
import com.eguolo.maintenance.entity.StatusLog;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data @Builder
public class StatusLogResponse {
    private Long id;
    private RequestStatus oldStatus;
    private RequestStatus newStatus;
    private String comment;
    private UserResponse changedBy;
    private LocalDateTime changedAt;

    public static StatusLogResponse from(StatusLog log) {
        return StatusLogResponse.builder()
                .id(log.getId())
                .oldStatus(log.getOldStatus())
                .newStatus(log.getNewStatus())
                .comment(log.getComment())
                .changedBy(UserResponse.from(log.getChangedBy()))
                .changedAt(log.getChangedAt())
                .build();
    }
}
