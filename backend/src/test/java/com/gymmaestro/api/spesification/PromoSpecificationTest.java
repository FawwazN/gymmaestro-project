package com.gymmaestro.api.spesification;

import com.gymmaestro.api.entity.Promo;
import com.gymmaestro.api.model.request.SearchPromoRequest;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.junit.jupiter.api.Test;
import org.springframework.data.jpa.domain.Specification;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class PromoSpecificationTest {

    @Test
    void getSpecification_withPromoCode() {
        SearchPromoRequest request = SearchPromoRequest.builder()
                .promoCode("DISC")
                .build();

        Specification<Promo> specification = PromoSpecification.getSpecification(request);

        Root<Promo> root = mock(Root.class);
        CriteriaQuery query = mock(CriteriaQuery.class);
        CriteriaBuilder cb = mock(CriteriaBuilder.class);

        Predicate predicate = mock(Predicate.class);

        when(cb.lower(any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(cb.like(any(), anyString())).thenReturn(predicate);
        when(query.where(any(Predicate[].class))).thenReturn(query);
        when(query.getRestriction()).thenReturn(predicate);

        Predicate result = specification.toPredicate(root, query, cb);

        assertNotNull(result);
    }

    @Test
    void getSpecification_withoutPromoCode() {
        SearchPromoRequest request = SearchPromoRequest.builder()
                .promoCode(null)
                .build();

        Specification<Promo> specification = PromoSpecification.getSpecification(request);

        Root<Promo> root = mock(Root.class);
        CriteriaQuery query = mock(CriteriaQuery.class);
        CriteriaBuilder cb = mock(CriteriaBuilder.class);

        Predicate predicate = mock(Predicate.class);

        when(query.where(any(Predicate[].class))).thenReturn(query);
        when(query.getRestriction()).thenReturn(predicate);

        Predicate result = specification.toPredicate(root, query, cb);

        assertNotNull(result);
    }
}
