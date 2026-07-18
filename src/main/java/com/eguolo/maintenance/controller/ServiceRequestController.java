package com.eguolo.maintenance.controller;

import com.eguolo.maintenance.dto.request.ServiceRequestCreateDto;
import com.eguolo.maintenance.dto.request.StatusUpdateDto;
import com.eguolo.maintenance.dto.response.PagedResponse;
import com.eguolo.maintenance.dto.response.ServiceRequestResponse;
import com.eguolo.maintenance.dto.response.StatusLogResponse;
import com.eguolo.maintenance.entity.RequestPriority;
import com.eguolo.maintenance.entity.RequestStatus;
import com.eguolo.maintenance.service.FileStorageService;
import com.eguolo.maintenance.service.ServiceRequestService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/requests")
@RequiredArgsConstructor
@Tag(name = "Service Requests")
public class ServiceRequestController {

    private final ServiceRequestService requestService;
    private final FileStorageService fileStorageService;

    @PostMapping
    @PreAuthorize("hasAnyRole('STUDENT','STAFF','ADMIN')")
    @Operation(summary = "Submit a new service request")
    public ResponseEntity<ServiceRequestResponse> create(@Valid @RequestBody ServiceRequestCreateDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(requestService.create(dto));
    }

    @GetMapping
    @Operation(summary = "List service requests (filtered by role automatically)")
    public ResponseEntity<PagedResponse<ServiceRequestResponse>> list(
            @RequestParam(required = false) RequestStatus status,
            @RequestParam(required = false) RequestPriority priority,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        var pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        return ResponseEntity.ok(requestService.list(status, priority, categoryId, keyword, pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a service request by ID")
    public ResponseEntity<ServiceRequestResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(requestService.getById(id));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('OFFICER','ADMIN')")
    @Operation(summary = "Update the status of a service request")
    public ResponseEntity<ServiceRequestResponse> updateStatus(@PathVariable Long id,
                                                                @Valid @RequestBody StatusUpdateDto dto) {
        return ResponseEntity.ok(requestService.updateStatus(id, dto));
    }

    @PostMapping(value = "/{id}/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload evidence image for a service request")
    public ResponseEntity<ServiceRequestResponse> uploadEvidence(@PathVariable Long id,
                                                                  @RequestParam("file") MultipartFile file) {
        String url = fileStorageService.store(file);
        return ResponseEntity.ok(requestService.setEvidenceUrl(id, url));
    }

    @GetMapping("/{id}/audit")
    @Operation(summary = "Get the status change audit trail for a request")
    public ResponseEntity<List<StatusLogResponse>> getAuditTrail(@PathVariable Long id) {
        return ResponseEntity.ok(requestService.getAuditTrail(id));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete a service request (admin only)")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        requestService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
