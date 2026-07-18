package com.eguolo.maintenance.service;

import com.eguolo.maintenance.dto.request.AssignmentCreateDto;
import com.eguolo.maintenance.dto.response.AssignmentResponse;
import com.eguolo.maintenance.dto.response.PagedResponse;
import com.eguolo.maintenance.entity.*;
import com.eguolo.maintenance.exception.BadRequestException;
import com.eguolo.maintenance.exception.ResourceNotFoundException;
import com.eguolo.maintenance.repository.AssignmentRepository;
import com.eguolo.maintenance.repository.ServiceRequestRepository;
import com.eguolo.maintenance.repository.StatusLogRepository;
import com.eguolo.maintenance.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AssignmentService {

    private final AssignmentRepository assignmentRepository;
    private final ServiceRequestRepository requestRepository;
    private final UserRepository userRepository;
    private final StatusLogRepository statusLogRepository;
    private final UserService userService;

    @Transactional
    public AssignmentResponse assign(AssignmentCreateDto dto) {
        User admin = userService.resolveCurrentUser();

        ServiceRequest request = requestRepository.findById(dto.getRequestId())
                .orElseThrow(() -> new ResourceNotFoundException("ServiceRequest", dto.getRequestId()));

        if (assignmentRepository.existsByRequestId(dto.getRequestId())) {
            throw new BadRequestException("Request is already assigned. Update the existing assignment instead.");
        }

        User officer = userRepository.findById(dto.getOfficerId())
                .orElseThrow(() -> new ResourceNotFoundException("User", dto.getOfficerId()));

        if (officer.getRole() != Role.OFFICER) {
            throw new BadRequestException("User is not a maintenance officer");
        }

        Assignment assignment = Assignment.builder()
                .request(request)
                .officer(officer)
                .assignedBy(admin)
                .notes(dto.getNotes())
                .build();

        request.setStatus(RequestStatus.ASSIGNED);
        requestRepository.save(request);

        statusLogRepository.save(StatusLog.builder()
                .request(request)
                .changedBy(admin)
                .oldStatus(RequestStatus.PENDING)
                .newStatus(RequestStatus.ASSIGNED)
                .comment("Assigned to officer: " + officer.getName())
                .build());

        return AssignmentResponse.from(assignmentRepository.save(assignment));
    }

    @Transactional(readOnly = true)
    public PagedResponse<AssignmentResponse> getMyAssignments(Pageable pageable) {
        User officer = userService.resolveCurrentUser();
        var page = assignmentRepository.findByOfficerId(officer.getId(), pageable);
        return PagedResponse.from(page.map(AssignmentResponse::from));
    }

    @Transactional(readOnly = true)
    public PagedResponse<AssignmentResponse> getAllAssignments(Pageable pageable) {
        var page = assignmentRepository.findAll(pageable);
        return PagedResponse.from(page.map(AssignmentResponse::from));
    }
}
