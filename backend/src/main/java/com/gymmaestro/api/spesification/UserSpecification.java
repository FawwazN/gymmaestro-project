package com.gymmaestro.api.spesification;

import com.gymmaestro.api.entity.User;
import com.gymmaestro.api.model.request.SearchUserRequest;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public class UserSpecification {
    public static Specification<User> getSpecification(SearchUserRequest request) {
        return (root, cq, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (request.getName() != null) {
                predicates.add(cb.like(cb.lower(root.get("name")), "%" + request.getName().toLowerCase() + "%"));
            }

            if (request.getEmail() != null) {
                predicates.add(cb.like(cb.lower(root.get("email")), "%" + request.getEmail().toLowerCase() + "%"));
            }

            if (request.getAddress() != null) {
                predicates.add(cb.like(cb.lower(root.get("address")), "%" + request.getAddress().toLowerCase() + "%"));
            }

            if (request.getBirthDate() != null) {
                predicates.add(cb.equal(root.get("birthDate"), request.getBirthDate()));
            }

            if (request.getRole() != null) {
                predicates.add(cb.equal(cb.lower(root.get("role").get("role")), request.getRole().toLowerCase()));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
