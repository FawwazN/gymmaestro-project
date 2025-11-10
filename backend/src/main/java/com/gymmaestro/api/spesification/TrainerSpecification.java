package com.gymmaestro.api.spesification;
import com.gymmaestro.api.entity.Trainer;
import com.gymmaestro.api.model.request.SearchTrainerRequest;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public class TrainerSpecification {
    public static Specification<Trainer> getSpecification(SearchTrainerRequest request) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (request.getName() != null && !request.getName().isEmpty()) {
                predicates.add(cb.like(cb.lower(root.get("user").get("name")),
                        "%" + request.getName().toLowerCase() + "%"));
            }

            if (request.getEmail() != null && !request.getEmail().isEmpty()) {
                predicates.add(cb.like(cb.lower(root.get("user").get("email")),
                        "%" + request.getEmail().toLowerCase() + "%"));
            }

            if (request.getAddress() != null && !request.getAddress().isEmpty()) {
                predicates.add(cb.like(cb.lower(root.get("user").get("address")),
                        "%" + request.getAddress().toLowerCase() + "%"));
            }

            if (request.getBirthDate() != null) {
                predicates.add(cb.equal(root.get("user").get("birthDate"), request.getBirthDate()));
            }

            if (request.getCapacity() != null) {
                predicates.add(cb.equal(root.get("capacity"), request.getCapacity()));
            }

            if (request.getId_user() != null && !request.getId_user().isEmpty()) {
                predicates.add(cb.equal(root.get("user").get("id"), request.getId_user()));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
