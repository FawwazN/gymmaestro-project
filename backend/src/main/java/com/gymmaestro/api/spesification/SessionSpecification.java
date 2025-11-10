package com.gymmaestro.api.spesification;

import com.gymmaestro.api.entity.Session;
import com.gymmaestro.api.model.request.SearchSessionRequest;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public class SessionSpecification {
    public static Specification<Session> getSpecification(SearchSessionRequest request) {
        return (root, cq, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if(request.getStartTime() != null){
                predicates.add(cb.equal(root.get("startTime"), request.getStartTime()));
            }


            if (request.getEndTime() != null) {
                predicates.add(cb.equal(root.get("endTime"), request.getEndTime()));
            }

            if (request.getPrice() != null) {
                predicates.add(cb.equal(root.get("price"), request.getPrice()));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
