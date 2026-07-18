package com.eguolo.maintenance.service;

import com.eguolo.maintenance.dto.request.ServiceRequestCreateDto;
import com.eguolo.maintenance.dto.request.StatusUpdateDto;
import com.eguolo.maintenance.dto.response.PagedResponse;
import com.eguolo.maintenance.dto.response.ServiceRequestResponse;
import com.eguolo.maintenance.dto.response.StatusLogResponse;
import com.eguolo.maintenance.entity.*;
import com.eguolo.maintenance.exception.BadRequestException;
import com.eguolo.maintenance.exception.ResourceNotFoundException;
import com.eguolo.maintenance.repository.RequestCategoryRepository;
import com.eguolo.maintenance.repository.ServiceRequestRepository;
import com.eguolo.maintenance.repository.StatusLogRepository;
import com.eguolo.maintenance.specification.ServiceRequestSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ServiceRequestService {

    private final ServiceRequestRepository requestRepository;
    private final RequestCategoryRepository categoryRepository;
    private final StatusLogRepository statusLogRepository;
    private final UserService userService;

    @Transactional
    public ServiceRequestResponse create(ServiceRequestCreateDto dto) {
        User submitter = userService.resolveCurrentUser();
        RequestCategory category = categoryRepository.findById(dto.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category", dto.getCategoryId()));

        ServiceRequest request = ServiceRequest.builder()
                .title(dto.getTitle())
                .description(dto.getDescription())
                .category(category)
                .location(dto.getLocation())
                .priority(dto.getPriority())
                .submitter(submitter)
                .build();

        ServiceRequest saved = requestRepository.save(request);

        statusLogRepository.save(StatusLog.builder()
                .request(saved)
                .changedBy(submitter)
                .newStatus(RequestStatus.PENDING)
                .comment("Request submitted")
                .build());

        return ServiceRequestResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public PagedResponse<ServiceRequestResponse> list(RequestStatus status,
                                                       RequestPriority priority,
                                                       Long categoryId,
                                                       String keyword,
                                                       Pageable pageable) {
        User current = userService.resolveCurrentUser();

        Long submitterFilter = switch (current.getRole()) {
            case STUDENT, STAFF -> current.getId();
            default -> null;
        };

        var spec = ServiceRequestSpecification.filter(submitterFilter, status, priority, categoryId, keyword);
        var page = requestRepository.findAll(spec, pageable);
        return PagedResponse.from(page.map(ServiceRequestResponse::from));
    }

    @Transactional(readOnly = true)
    public ServiceRequestResponse getById(Long id) {
        return ServiceRequestResponse.from(findById(id));
    }

    @Transactional
    public ServiceRequestResponse updateStatus(Long id, StatusUpdateDto dto) {
        User actor = userService.resolveCurrentUser();
        ServiceRequest request = findById(id);

        RequestStatus oldStatus = request.getStatus();
        request.setStatus(dto.getStatus());
        requestRepository.save(request);

        statusLogRepository.save(StatusLog.builder()
                .request(request)
                .changedBy(actor)
                .oldStatus(oldStatus)
                .newStatus(dto.getStatus())
                .comment(dto.getComment())
                .build());

        return ServiceRequestResponse.from(request);
    }

    @Transactional
    public ServiceRequestResponse setEvidenceUrl(Long id, String url) {
        User current = userService.resolveCurrentUser();
        ServiceRequest request = findById(id);

        if (!request.getSubmitter().getId().equals(current.getId())
                && current.getRole() != Role.ADMIN) {
            throw new AccessDeniedException("You cannot upload evidence for this request");
        }

        request.setEvidenceUrl(url);
        return ServiceRequestResponse.from(requestRepository.save(request));
    }

    @Transactional
    public void delete(Long id) {
        if (!requestRepository.existsById(id)) {
            throw new ResourceNotFoundException("ServiceRequest", id);
        }
        requestRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public List<StatusLogResponse> getAuditTrail(Long id) {
        if (!requestRepository.existsById(id)) {
            throw new ResourceNotFoundException("ServiceRequest", id);
        }
        return statusLogRepository.findByRequestIdOrderByChangedAtDesc(id)
                .stream().map(StatusLogResponse::from).toList();
    }

    private ServiceRequest findById(Long id) {
        return requestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ServiceRequest", id));
    }
}
