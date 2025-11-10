package com.gymmaestro.api.spesification;

import com.gymmaestro.api.entity.Member;
import com.gymmaestro.api.entity.Presence;
import com.gymmaestro.api.entity.User;
import com.gymmaestro.api.model.request.SearchPresenceRequest;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.data.jpa.domain.Specification;

import java.util.Date;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class PresenceSpecificationTest {

    @Test
    void getSpecification() {
        SearchPresenceRequest request = new SearchPresenceRequest();
        request.setName("john");
        request.setPresenceDate(new Date());

        Specification<Presence> spec = PresenceSpecification.getSpecification(request);

        Root<Presence> root = mock(Root.class);
        CriteriaQuery<?> query = mock(CriteriaQuery.class);
        CriteriaBuilder cb = mock(CriteriaBuilder.class);

        Path memberPath = mock(Path.class);
        Path userPath = mock(Path.class);
        Path namePath = mock(Path.class);
        Path presenceDatePath = mock(Path.class);

        when(root.get("member")).thenReturn(memberPath);
        when(memberPath.get("user")).thenReturn(userPath);
        when(userPath.get("name")).thenReturn(namePath);
        when(root.get("presenceDate")).thenReturn(presenceDatePath);

        Expression<String> lowerNameExpression = mock(Expression.class);
        when(cb.lower(namePath)).thenReturn(lowerNameExpression);

        Predicate namePredicate = mock(Predicate.class);
        when(cb.like(lowerNameExpression, "%john%")).thenReturn(namePredicate);

        Expression<Date> dateExpression = mock(Expression.class);
        when(cb.function(eq("date"), eq(Date.class), eq(presenceDatePath))).thenReturn(dateExpression);

        Predicate datePredicate = mock(Predicate.class);
        when(cb.equal(dateExpression, request.getPresenceDate())).thenReturn(datePredicate);

        Predicate combinedPredicate = mock(Predicate.class);
        when(cb.and(any(Predicate[].class))).thenReturn(combinedPredicate);

        Predicate result = spec.toPredicate(root, query, cb);

        assertNotNull(result);
    }
}
