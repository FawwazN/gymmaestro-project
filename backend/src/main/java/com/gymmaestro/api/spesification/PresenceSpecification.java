package com.gymmaestro.api.spesification;

import com.gymmaestro.api.entity.Presence;
import com.gymmaestro.api.model.request.SearchPresenceRequest;
import com.gymmaestro.api.model.response.PresenceResponse;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public class PresenceSpecification {

    public static Specification<Presence> getSpecification(SearchPresenceRequest request) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (request.getName() != null && !request.getName().isEmpty()) {
                predicates.add(cb.like(cb.lower(root.get("member").get("user").get("name")), "%" + request.getName().toLowerCase() + "%"));
            }

            if (request.getPresenceDate() != null) {
                predicates.add(cb.equal(cb.function("date", java.sql.Date.class, root.get("presenceDatetime")), request.getPresenceDate()));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
