package com.gymmaestro.api.spesification;

import com.gymmaestro.api.entity.Member;
import com.gymmaestro.api.model.request.SearchMemberRequest;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public class MemberSpecification {
    public static Specification<Member> getSpecification(SearchMemberRequest request) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (request.getName() != null && !request.getName().isEmpty()) {
                predicates.add(cb.like(cb.lower(root.get("user").get("name")), "%" + request.getName().toLowerCase() + "%"));
            }

            if (request.getEmail() != null && !request.getEmail().isEmpty()) {
                predicates.add(cb.like(cb.lower(root.get("user").get("email")), "%" + request.getEmail().toLowerCase() + "%"));
            }

            if (request.getAddress() != null && !request.getAddress().isEmpty()) {
                predicates.add(cb.like(cb.lower(root.get("user").get("address")), "%" + request.getAddress().toLowerCase() + "%"));
            }

            if (request.getBirthDate() != null) {
                predicates.add(cb.equal(root.get("user").get("birthDate"), request.getBirthDate()));
            }

            if (request.getIsActive() != null) {
                predicates.add(cb.equal(root.get("isActive"), request.getIsActive()));
            } else {
                predicates.add(cb.isTrue(root.get("isActive"))); // default cuma ambil yang aktif
            }

            if (request.getJoinDate() != null) {
                predicates.add(cb.equal(root.get("joinDate"), request.getJoinDate()));
            }

            if (request.getExpiredDate() != null) {
                predicates.add(cb.equal(root.get("expiredDate"), request.getExpiredDate()));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

}
