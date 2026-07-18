package com.eguolo.maintenance.dto.request;

import com.eguolo.maintenance.entity.RequestStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class StatusUpdateDto {

    @NotNull
    private RequestStatus status;

    private String comment;
}
