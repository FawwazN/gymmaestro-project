package com.gymmaestro.api.spesification;

import com.gymmaestro.api.entity.Reservation;
import com.gymmaestro.api.model.request.SearchReservationRequest;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

public class ReservationSpecification {
    public static Specification<Reservation> getSpecification(SearchReservationRequest request) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (StringUtils.hasText(request.getUserName())) {
                Join<Object, Object> userJoin = root.join("user");
                predicates.add(cb.like(cb.lower(userJoin.get("name")), "%" + request.getUserName().toLowerCase() + "%"));
            }

            if (request.getDate() != null) {
                predicates.add(cb.equal(root.get("date"), request.getDate()));
            }

            if (StringUtils.hasText(request.getReservationCode())) {
                predicates.add(cb.like(cb.upper(root.get("reservationCode")), "%" + request.getReservationCode().toUpperCase() + "%"));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
