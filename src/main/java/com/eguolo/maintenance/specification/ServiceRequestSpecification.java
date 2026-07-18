package com.eguolo.maintenance.specification;

import com.eguolo.maintenance.entity.RequestPriority;
import com.eguolo.maintenance.entity.RequestStatus;
import com.eguolo.maintenance.entity.ServiceRequest;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public class ServiceRequestSpecification {

    public static Specification<ServiceRequest> filter(Long submitterId,
                                                        RequestStatus status,
                                                        RequestPriority priority,
                                                        Long categoryId,
                                                        String keyword) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (submitterId != null) {
                predicates.add(cb.equal(root.get("submitter").get("id"), submitterId));
            }
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            if (priority != null) {
                predicates.add(cb.equal(root.get("priority"), priority));
            }
            if (categoryId != null) {
                predicates.add(cb.equal(root.get("category").get("id"), categoryId));
            }
            if (keyword != null && !keyword.isBlank()) {
                String pattern = "%" + keyword.toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("title")), pattern),
                        cb.like(cb.lower(root.get("description")), pattern),
                        cb.like(cb.lower(root.get("location")), pattern)
                ));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
