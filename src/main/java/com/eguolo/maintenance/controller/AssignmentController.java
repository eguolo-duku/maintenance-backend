package com.eguolo.maintenance.controller;

import com.eguolo.maintenance.dto.request.AssignmentCreateDto;
import com.eguolo.maintenance.dto.response.AssignmentResponse;
import com.eguolo.maintenance.dto.response.PagedResponse;
import com.eguolo.maintenance.service.AssignmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/assignments")
@RequiredArgsConstructor
@Tag(name = "Assignments")
public class AssignmentController {

    private final AssignmentService assignmentService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Assign a maintenance officer to a service request")
    public ResponseEntity<AssignmentResponse> assign(@Valid @RequestBody AssignmentCreateDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(assignmentService.assign(dto));
    }

    @GetMapping("/my")
    @PreAuthorize("hasRole('OFFICER')")
    @Operation(summary = "Get assignments for the currently logged-in officer")
    public ResponseEntity<PagedResponse<AssignmentResponse>> myAssignments(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        var pageable = PageRequest.of(page, size, Sort.by("assignedAt").descending());
        return ResponseEntity.ok(assignmentService.getMyAssignments(pageable));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "List all assignments (admin only)")
    public ResponseEntity<PagedResponse<AssignmentResponse>> allAssignments(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        var pageable = PageRequest.of(page, size, Sort.by("assignedAt").descending());
        return ResponseEntity.ok(assignmentService.getAllAssignments(pageable));
    }
}
