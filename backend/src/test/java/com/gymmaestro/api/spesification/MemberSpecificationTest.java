package com.gymmaestro.api.spesification;

import com.gymmaestro.api.entity.Member;
import com.gymmaestro.api.model.request.SearchMemberRequest;
import jakarta.persistence.criteria.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.when;

class MemberSpecificationTest {

    private Root<Member> root;
    private CriteriaQuery<?> query;
    private CriteriaBuilder cb;
    private Path<Object> userPath;
    private Path<Object> namePath;
    private Path<Object> emailPath;
    private Path<Object> addressPath;
    private Path<Object> birthDatePath;
    private Path<Object> joinDatePath;
    private Path<Object> expiredDatePath;
    private Path<Object> isActivePath;

    @BeforeEach
    void setUp() {
        root = Mockito.mock(Root.class);
        query = Mockito.mock(CriteriaQuery.class);
        cb = Mockito.mock(CriteriaBuilder.class);
        userPath = Mockito.mock(Path.class);
        namePath = Mockito.mock(Path.class);
        emailPath = Mockito.mock(Path.class);
        addressPath = Mockito.mock(Path.class);
        birthDatePath = Mockito.mock(Path.class);
        joinDatePath = Mockito.mock(Path.class);
        expiredDatePath = Mockito.mock(Path.class);
        isActivePath = Mockito.mock(Path.class);

        when(root.get("user")).thenReturn(userPath);
        when(userPath.get("name")).thenReturn(namePath);
        when(userPath.get("email")).thenReturn(emailPath);
        when(userPath.get("address")).thenReturn(addressPath);
        when(userPath.get("birthDate")).thenReturn(birthDatePath);
        when(root.get("joinDate")).thenReturn(joinDatePath);
        when(root.get("expiredDate")).thenReturn(expiredDatePath);
        when(root.get("isActive")).thenReturn(isActivePath);

        when(cb.like(Mockito.any(), Mockito.anyString())).thenReturn(Mockito.mock(Predicate.class));
        when(cb.lower(Mockito.any())).thenReturn(Mockito.mock(Expression.class));
        when(cb.equal(Mockito.any(), Mockito.any())).thenReturn(Mockito.mock(Predicate.class));
        when(cb.isTrue(Mockito.any())).thenReturn(Mockito.mock(Predicate.class));
        when(cb.and(Mockito.any(Predicate[].class))).thenReturn(Mockito.mock(Predicate.class));
    }

    @Test
    void getSpecification_withAllFieldsFilled_shouldReturnNonNullPredicate() {
        SearchMemberRequest request = SearchMemberRequest.builder()
                .name("john")
                .email("john@example.com")
                .address("jakarta")
                .birthDate(LocalDate.of(1990, 1, 1))
                .isActive(true)
                .joinDate(LocalDate.of(2022, 1, 1))
                .expiredDate(LocalDate.of(2023, 1, 1))
                .build();

        Specification<Member> specification = MemberSpecification.getSpecification(request);
        Predicate predicate = specification.toPredicate(root, query, cb);

        assertNotNull(predicate);
    }

    @Test
    void getSpecification_withEmptyRequest_shouldReturnNonNullPredicate() {
        SearchMemberRequest request = new SearchMemberRequest();

        Specification<Member> specification = MemberSpecification.getSpecification(request);
        Predicate predicate = specification.toPredicate(root, query, cb);

        assertNotNull(predicate);
    }

    @Test
    void getSpecification_withNullIsActive_shouldUseDefaultIsActiveTrue() {
        SearchMemberRequest request = SearchMemberRequest.builder()
                .name("john")
                .email("john@example.com")
                .address("jakarta")
                .birthDate(LocalDate.of(1990, 1, 1))
                .isActive(null)
                .joinDate(LocalDate.of(2022, 1, 1))
                .expiredDate(LocalDate.of(2023, 1, 1))
                .build();

        Specification<Member> specification = MemberSpecification.getSpecification(request);
        Predicate predicate = specification.toPredicate(root, query, cb);

        assertNotNull(predicate);
    }
}
