package com.gymmaestro.api.spesification;

import com.gymmaestro.api.entity.Session;
import com.gymmaestro.api.model.request.SearchSessionRequest;
import jakarta.persistence.criteria.*;
import org.junit.jupiter.api.Test;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class SessionSpecificationTest {

    @Test
    void getSpecification() {
        SearchSessionRequest request = SearchSessionRequest.builder()
                .startTime(LocalTime.of(8, 0))
                .endTime(LocalTime.of(10, 0))
                .price(50000)
                .build();

        Specification<Session> specification = SessionSpecification.getSpecification(request);

        Root<Session> root = mock(Root.class);
        CriteriaQuery<?> query = mock(CriteriaQuery.class);
        CriteriaBuilder cb = mock(CriteriaBuilder.class);

        Path<Object> startTimePath = mock(Path.class);
        Path<Object> endTimePath = mock(Path.class);
        Path<Object> pricePath = mock(Path.class);

        Predicate startTimePredicate = mock(Predicate.class);
        Predicate endTimePredicate = mock(Predicate.class);
        Predicate pricePredicate = mock(Predicate.class);

        when(root.get("startTime")).thenReturn(startTimePath);
        when(cb.equal(startTimePath, request.getStartTime())).thenReturn(startTimePredicate);

        when(root.get("endTime")).thenReturn(endTimePath);
        when(cb.equal(endTimePath, request.getEndTime())).thenReturn(endTimePredicate);

        when(root.get("price")).thenReturn(pricePath);
        when(cb.equal(pricePath, request.getPrice())).thenReturn(pricePredicate);

        when(cb.and(any(Predicate[].class))).thenReturn(mock(Predicate.class));

        assertNotNull(specification.toPredicate(root, query, cb));
    }
}
