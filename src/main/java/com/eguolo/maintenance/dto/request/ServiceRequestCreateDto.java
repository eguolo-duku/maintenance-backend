package com.eguolo.maintenance.dto.request;

import com.eguolo.maintenance.entity.RequestPriority;
import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class ServiceRequestCreateDto {

    @NotBlank
    @Size(min = 5, max = 200)
    private String title;

    @NotBlank
    @Size(min = 10)
    private String description;

    @NotNull
    private Long categoryId;

    @NotBlank
    @Size(max = 200)
    private String location;

    private RequestPriority priority = RequestPriority.MEDIUM;
}
