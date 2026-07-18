package com.eguolo.maintenance.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AssignmentCreateDto {

    @NotNull
    private Long requestId;

    @NotNull
    private Long officerId;

    private String notes;
}
