package com.gymmaestro.api.spesification;

import com.gymmaestro.api.entity.Transaction;
import com.gymmaestro.api.model.request.SearchTransactionRequest;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;

public class TransactionSpecification {
    public static Specification<Transaction> getSpecification(SearchTransactionRequest request) {
        return (root, query, criteriaBuilder) -> {
            var predicates = criteriaBuilder.conjunction();

            if (request.getTransactionType() != null) {
                if (request.getTransactionType().equalsIgnoreCase("member")) {
                    predicates = criteriaBuilder.and(predicates,
                            criteriaBuilder.isNotNull(root.get("member")),
                            criteriaBuilder.isNull(root.get("reservation"))
                    );
                } else if (request.getTransactionType().equalsIgnoreCase("reservation")) {
                    predicates = criteriaBuilder.and(predicates,
                            criteriaBuilder.isNotNull(root.get("reservation")),
                            criteriaBuilder.isNull(root.get("member"))
                    );
                }
            }

            if (request.getDate() != null) {
                LocalDate localDate = request.getDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
                Date startOfDay = Date.from(localDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
                Date endOfDay = Date.from(localDate.plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant());

                predicates = criteriaBuilder.and(predicates,
                        criteriaBuilder.between(root.get("createdAt"), startOfDay, endOfDay));
            }


            return predicates;
        };
    }
    public static Specification<Transaction> withFilters(Date start, Date end, String method, String type) {
        return (Root<Transaction> root, CriteriaQuery<?> query, CriteriaBuilder cb) -> {
            Predicate predicate = cb.conjunction();

            if (start != null && end != null) {
                predicate = cb.and(predicate, cb.between(root.get("createdAt"), start, end));
            }

            if (method != null && !method.isEmpty()) {
                predicate = cb.and(predicate,
                        cb.equal(cb.lower(root.get("paymentMethod")), method.toLowerCase()));
            }

            if (type != null && !type.isEmpty()) {
                if (type.equalsIgnoreCase("reservation")) {
                    predicate = cb.and(predicate, cb.isNotNull(root.get("reservation")));
                } else if (type.equalsIgnoreCase("others")) {
                    predicate = cb.and(predicate, cb.isNull(root.get("reservation")));
                }
            }

            return predicate;
        };
    }
}
