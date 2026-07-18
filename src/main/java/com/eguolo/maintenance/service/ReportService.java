package com.eguolo.maintenance.service;

import com.eguolo.maintenance.entity.RequestStatus;
import com.eguolo.maintenance.entity.ServiceRequest;
import com.eguolo.maintenance.repository.ServiceRequestRepository;
import com.opencsv.CSVWriter;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.StringWriter;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReportService {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final ServiceRequestRepository requestRepository;

    @Transactional(readOnly = true)
    public String exportToCsv(RequestStatus status) {
        List<ServiceRequest> requests = (status != null)
                ? requestRepository.findByStatus(status)
                : requestRepository.findAll();

        StringWriter sw = new StringWriter();
        try (CSVWriter writer = new CSVWriter(sw)) {
            writer.writeNext(new String[]{
                    "ID", "Title", "Category", "Location", "Status", "Priority",
                    "Submitter", "Submitted At", "Updated At"});

            for (ServiceRequest r : requests) {
                writer.writeNext(new String[]{
                        String.valueOf(r.getId()),
                        r.getTitle(),
                        r.getCategory().getName(),
                        r.getLocation(),
                        r.getStatus().name(),
                        r.getPriority().name(),
                        r.getSubmitter().getName(),
                        r.getCreatedAt().format(FMT),
                        r.getUpdatedAt().format(FMT)
                });
            }
        } catch (Exception ex) {
            throw new RuntimeException("CSV generation failed", ex);
        }

        return sw.toString();
    }
}
