package com.gymmaestro.api.spesification;

import com.gymmaestro.api.entity.Reservation;
import com.gymmaestro.api.model.request.SearchReservationRequest;
import jakarta.persistence.criteria.*;
import org.junit.jupiter.api.Test;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

class ReservationSpecificationTest {

    @Test
    void getSpecification_withAllFields() {
        SearchReservationRequest request = SearchReservationRequest.builder()
                .userName("john")
                .date(LocalDate.now())
                .reservationCode("RESV123")
                .build();

        Specification<Reservation> specification = ReservationSpecification.getSpecification(request);

        Root<Reservation> root = mock(Root.class);
        CriteriaQuery<?> query = mock(CriteriaQuery.class);
        CriteriaBuilder cb = mock(CriteriaBuilder.class);

        Join<Object, Object> userJoin = mock(Join.class);
        Path namePath = mock(Path.class);
        Path datePath = mock(Path.class);
        Path reservationCodePath = mock(Path.class);

        when(root.join("user")).thenReturn(userJoin);
        when(userJoin.get("name")).thenReturn(namePath);
        when(cb.lower(namePath)).thenReturn(namePath);
        when(cb.like(namePath, "%john%")).thenReturn(mock(Predicate.class));

        when(root.get("date")).thenReturn(datePath);
        when(cb.equal(datePath, request.getDate())).thenReturn(mock(Predicate.class));

        when(root.get("reservationCode")).thenReturn(reservationCodePath);
        when(cb.upper(reservationCodePath)).thenReturn(reservationCodePath);
        when(cb.like(reservationCodePath, "%RESV123%")).thenReturn(mock(Predicate.class));

        when(cb.and(any(Predicate[].class))).thenReturn(mock(Predicate.class));

        assertNotNull(specification.toPredicate(root, query, cb));
    }

    @Test
    void getSpecification_withoutUserName() {
        SearchReservationRequest request = SearchReservationRequest.builder()
                .userName(null)
                .date(LocalDate.now())
                .reservationCode("RESV123")
                .build();

        Specification<Reservation> specification = ReservationSpecification.getSpecification(request);

        Root<Reservation> root = mock(Root.class);
        CriteriaQuery<?> query = mock(CriteriaQuery.class);
        CriteriaBuilder cb = mock(CriteriaBuilder.class);

        Path datePath = mock(Path.class);
        Path reservationCodePath = mock(Path.class);

        when(root.get("date")).thenReturn(datePath);
        when(cb.equal(datePath, request.getDate())).thenReturn(mock(Predicate.class));

        when(root.get("reservationCode")).thenReturn(reservationCodePath);
        when(cb.upper(reservationCodePath)).thenReturn(reservationCodePath);
        when(cb.like(reservationCodePath, "%RESV123%")).thenReturn(mock(Predicate.class));

        when(cb.and(any(Predicate[].class))).thenReturn(mock(Predicate.class));

        assertNotNull(specification.toPredicate(root, query, cb));
    }

    @Test
    void getSpecification_withoutDate() {
        SearchReservationRequest request = SearchReservationRequest.builder()
                .userName("john")
                .date(null)
                .reservationCode("RESV123")
                .build();

        Specification<Reservation> specification = ReservationSpecification.getSpecification(request);

        Root<Reservation> root = mock(Root.class);
        CriteriaQuery<?> query = mock(CriteriaQuery.class);
        CriteriaBuilder cb = mock(CriteriaBuilder.class);

        Join<Object, Object> userJoin = mock(Join.class);
        Path namePath = mock(Path.class);
        Path reservationCodePath = mock(Path.class);

        when(root.join("user")).thenReturn(userJoin);
        when(userJoin.get("name")).thenReturn(namePath);
        when(cb.lower(namePath)).thenReturn(namePath);
        when(cb.like(namePath, "%john%")).thenReturn(mock(Predicate.class));

        when(root.get("reservationCode")).thenReturn(reservationCodePath);
        when(cb.upper(reservationCodePath)).thenReturn(reservationCodePath);
        when(cb.like(reservationCodePath, "%RESV123%")).thenReturn(mock(Predicate.class));

        when(cb.and(any(Predicate[].class))).thenReturn(mock(Predicate.class));

        assertNotNull(specification.toPredicate(root, query, cb));
    }

    @Test
    void getSpecification_withoutReservationCode() {
        SearchReservationRequest request = SearchReservationRequest.builder()
                .userName("john")
                .date(LocalDate.now())
                .reservationCode(null)
                .build();

        Specification<Reservation> specification = ReservationSpecification.getSpecification(request);

        Root<Reservation> root = mock(Root.class);
        CriteriaQuery<?> query = mock(CriteriaQuery.class);
        CriteriaBuilder cb = mock(CriteriaBuilder.class);

        Join<Object, Object> userJoin = mock(Join.class);
        Path namePath = mock(Path.class);
        Path datePath = mock(Path.class);

        when(root.join("user")).thenReturn(userJoin);
        when(userJoin.get("name")).thenReturn(namePath);
        when(cb.lower(namePath)).thenReturn(namePath);
        when(cb.like(namePath, "%john%")).thenReturn(mock(Predicate.class));

        when(root.get("date")).thenReturn(datePath);
        when(cb.equal(datePath, request.getDate())).thenReturn(mock(Predicate.class));

        when(cb.and(any(Predicate[].class))).thenReturn(mock(Predicate.class));

        assertNotNull(specification.toPredicate(root, query, cb));
    }

    @Test
    void getSpecification_withEmptyRequest() {
        SearchReservationRequest request = SearchReservationRequest.builder()
                .userName(null)
                .date(null)
                .reservationCode(null)
                .build();

        Specification<Reservation> specification = ReservationSpecification.getSpecification(request);

        Root<Reservation> root = mock(Root.class);
        CriteriaQuery<?> query = mock(CriteriaQuery.class);
        CriteriaBuilder cb = mock(CriteriaBuilder.class);

        when(cb.and(any(Predicate[].class))).thenReturn(mock(Predicate.class));

        assertNotNull(specification.toPredicate(root, query, cb));
    }
}
