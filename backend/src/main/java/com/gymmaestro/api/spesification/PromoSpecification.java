package com.gymmaestro.api.spesification;

import com.gymmaestro.api.entity.Promo;
import com.gymmaestro.api.model.request.SearchPromoRequest;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public class PromoSpecification {
    public static Specification<Promo> getSpecification(SearchPromoRequest request){
        return (root,cq,cb) ->{
            List<jakarta.persistence.criteria.Predicate> predicates = new ArrayList<>();

            if (request.getPromoCode() != null && !request.getPromoCode().isEmpty()) {
                predicates.add(cb.like(cb.lower(root.get("promoCode")), "%" + request.getPromoCode().toLowerCase() + "%"));
            }


            assert cq != null;
            return cq.where(predicates.toArray(new Predicate[]{})).getRestriction();
        };

    }
}

