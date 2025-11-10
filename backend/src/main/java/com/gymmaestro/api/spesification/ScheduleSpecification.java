package com.gymmaestro.api.spesification;

import com.gymmaestro.api.entity.Schedule;
import com.gymmaestro.api.model.request.SearchScheduleRequest;
import com.gymmaestro.api.model.response.ScheduleResponse;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public class ScheduleSpecification {
    public static Specification<Schedule> getSpecification(SearchScheduleRequest request) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (request.getId_member() != null) {
                predicates.add(cb.equal(root.get("member").get("id"), request.getId_member()));
            }

            if (request.getId_trainer() != null) {
                predicates.add(cb.equal(root.get("trainer").get("id"), request.getId_trainer()));
            }


            if (request.getDay() != null && !request.getDay().isEmpty()) {
                predicates.add(cb.equal(cb.lower(root.get("day")), request.getDay().toLowerCase()));
            }

            if (request.getStatus() != null && !request.getStatus().isBlank()) {
                String keyword = "%" + request.getStatus().toLowerCase() + "%";
                predicates.add(cb.like(cb.lower(root.get("status")), keyword));
            }


            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
