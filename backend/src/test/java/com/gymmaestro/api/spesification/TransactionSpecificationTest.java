package com.gymmaestro.api.spesification;

import com.gymmaestro.api.entity.Transaction;
import com.gymmaestro.api.model.request.SearchTransactionRequest;
import jakarta.persistence.criteria.*;
import org.junit.jupiter.api.Test;
import org.springframework.data.jpa.domain.Specification;

import java.util.Calendar;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TransactionSpecificationTest {

    @Test
    void testGetSpecification_withReservationType() {
        Calendar calendar = Calendar.getInstance();
        calendar.set(2023, Calendar.APRIL, 21, 10, 0, 0);
        Date date = calendar.getTime();

        SearchTransactionRequest request = SearchTransactionRequest.builder()
                .transactionType("reservation")
                .date(date)
                .build();

        Specification<Transaction> spec = TransactionSpecification.getSpecification(request);

        Root<Transaction> root = mock(Root.class);
        CriteriaQuery<?> query = mock(CriteriaQuery.class);
        CriteriaBuilder cb = mock(CriteriaBuilder.class);

        Path<Object> memberPath = mock(Path.class);
        Path<Object> reservationPath = mock(Path.class);
        Path<Date> createdAtPath = mock(Path.class);
        Predicate p1 = mock(Predicate.class);
        Predicate p2 = mock(Predicate.class);
        Predicate p3 = mock(Predicate.class);
        Predicate p4 = mock(Predicate.class);

        when(cb.conjunction()).thenReturn(p1);
        when(root.get("member")).thenReturn(memberPath);
        when(cb.isNull(memberPath)).thenReturn(p2);
        when(root.get("reservation")).thenReturn(reservationPath);
        when(cb.isNotNull(reservationPath)).thenReturn(p3);
        when(cb.and(p1, p2, p3)).thenReturn(p4);

        when(cb.between(eq(createdAtPath), any(Date.class), any(Date.class))).thenReturn(p1);
        when(cb.and(p4, p1)).thenReturn(p2);

        assertNotNull(spec);
    }


    @Test
    void testGetSpecification_withNoTransactionTypeAndDate() {
        SearchTransactionRequest request = SearchTransactionRequest.builder()
                .transactionType(null)
                .date(null)
                .build();

        Specification<Transaction> spec = TransactionSpecification.getSpecification(request);

        Root<Transaction> root = mock(Root.class);
        CriteriaQuery<?> query = mock(CriteriaQuery.class);
        CriteriaBuilder cb = mock(CriteriaBuilder.class);

        Path<Object> memberPath = mock(Path.class);
        Path<Object> reservationPath = mock(Path.class);
        Path<Date> createdAtPath = mock(Path.class);
        Predicate p1 = mock(Predicate.class);

        when(cb.conjunction()).thenReturn(p1);
        when(cb.between(eq(createdAtPath), any(Date.class), any(Date.class))).thenReturn(p1);
    }

    @Test
    void testWithFilters_withNoParameters() {
        Specification<Transaction> spec = TransactionSpecification.withFilters(null, null, null, null);

        Root<Transaction> root = mock(Root.class);
        CriteriaQuery<?> query = mock(CriteriaQuery.class);
        CriteriaBuilder cb = mock(CriteriaBuilder.class);

        Path<Date> createdAtPath = mock(Path.class);
        Path<String> paymentMethodPath = mock(Path.class);
        Path<Object> reservationPath = mock(Path.class);
        Predicate p1 = mock(Predicate.class);

        when(cb.conjunction()).thenReturn(p1);
        when(cb.between(createdAtPath, (Date) null, (Date) null)).thenReturn(p1);
        when(cb.and(p1)).thenReturn(p1);
    }

    @Test
    void testWithFilters_withDifferentMethodAndType() {
        Calendar calStart = Calendar.getInstance();
        calStart.set(2023, Calendar.MARCH, 10, 0, 0, 0);
        Date start = calStart.getTime();

        Calendar calEnd = Calendar.getInstance();
        calEnd.set(2023, Calendar.MARCH, 12, 0, 0, 0);
        Date end = calEnd.getTime();

        String method = "cash";
        String type = "others";

        Specification<Transaction> spec = TransactionSpecification.withFilters(start, end, method, type);

        Root<Transaction> root = mock(Root.class);
        CriteriaQuery<?> query = mock(CriteriaQuery.class);
        CriteriaBuilder cb = mock(CriteriaBuilder.class);

        Path<Date> createdAtPath = mock(Path.class);
        Path<String> paymentMethodPath = mock(Path.class);
        Path<Object> reservationPath = mock(Path.class);
        Predicate p1 = mock(Predicate.class);
        Predicate p2 = mock(Predicate.class);
        Predicate p3 = mock(Predicate.class);

        when(cb.conjunction()).thenReturn(p1);
        when(cb.between(createdAtPath, start, end)).thenReturn(p2);
        when(cb.and(p1, p2)).thenReturn(p3);

        when(cb.lower(paymentMethodPath)).thenReturn(paymentMethodPath);
        when(cb.equal(paymentMethodPath, "cash")).thenReturn(p2);
        when(cb.and(p3, p2)).thenReturn(p1);

        when(root.get("reservation")).thenReturn(reservationPath);
        when(cb.isNull(reservationPath)).thenReturn(p2);
        when(cb.and(p1, p2)).thenReturn(p3);
    }

}