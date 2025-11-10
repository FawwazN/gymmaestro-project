package com.gymmaestro.api.spesification;

import com.gymmaestro.api.entity.User;
import com.gymmaestro.api.model.request.SearchUserRequest;
import jakarta.persistence.criteria.*;
import org.junit.jupiter.api.Test;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UserSpecificationTest {

    @Test
    void testGetSpecificationWithNameOnly() {
        SearchUserRequest request = SearchUserRequest.builder()
                .name("Agus")
                .build();

        Specification<User> specification = UserSpecification.getSpecification(request);

        assertNotNull(specification);

        Root<User> root = mock(Root.class);
        CriteriaQuery<?> query = mock(CriteriaQuery.class);
        CriteriaBuilder cb = mock(CriteriaBuilder.class);

        Predicate p = mock(Predicate.class);
        when(cb.like(any(), anyString())).thenReturn(p);
        when(cb.lower(root.get("name"))).thenReturn(mock(Path.class));
        when(cb.and(p)).thenReturn(p);

        specification.toPredicate(root, query, cb);
        verify(cb).like(any(), anyString());
    }

    @Test
    void testGetSpecificationWithEmailOnly() {
        SearchUserRequest request = SearchUserRequest.builder()
                .email("agus@gmail.com")
                .build();

        Specification<User> specification = UserSpecification.getSpecification(request);

        assertNotNull(specification);

        Root<User> root = mock(Root.class);
        CriteriaQuery<?> query = mock(CriteriaQuery.class);
        CriteriaBuilder cb = mock(CriteriaBuilder.class);

        Predicate p = mock(Predicate.class);
        when(cb.like(any(), anyString())).thenReturn(p);
        when(cb.lower(root.get("email"))).thenReturn(mock(Path.class));
        when(cb.and(p)).thenReturn(p);

        specification.toPredicate(root, query, cb);
        verify(cb).like(any(), anyString());
    }

    @Test
    void testGetSpecificationWithAddressOnly() {
        SearchUserRequest request = SearchUserRequest.builder()
                .address("Jl. Kenangan No. 12")
                .build();

        Specification<User> specification = UserSpecification.getSpecification(request);

        assertNotNull(specification);

        Root<User> root = mock(Root.class);
        CriteriaQuery<?> query = mock(CriteriaQuery.class);
        CriteriaBuilder cb = mock(CriteriaBuilder.class);

        Predicate p = mock(Predicate.class);
        when(cb.like(any(), anyString())).thenReturn(p);
        when(cb.lower(root.get("address"))).thenReturn(mock(Path.class));
        when(cb.and(p)).thenReturn(p);

        specification.toPredicate(root, query, cb);
        verify(cb).like(any(), anyString());
    }

    @Test
    void testGetSpecificationWithBirthDateOnly() {
        SearchUserRequest request = SearchUserRequest.builder()
                .birthDate(LocalDate.of(1995, 5, 20))
                .build();

        Specification<User> specification = UserSpecification.getSpecification(request);

        assertNotNull(specification);

        Root<User> root = mock(Root.class);
        CriteriaQuery<?> query = mock(CriteriaQuery.class);
        CriteriaBuilder cb = mock(CriteriaBuilder.class);

        Predicate p = mock(Predicate.class);
        when(cb.equal(root.get("birthDate"), request.getBirthDate())).thenReturn(p);
        when(cb.and(p)).thenReturn(p);

        specification.toPredicate(root, query, cb);
        verify(cb).equal(root.get("birthDate"), request.getBirthDate());
    }

    @Test
    void testGetSpecificationWithRoleOnly() {
        SearchUserRequest request = SearchUserRequest.builder()
                .role("ADMIN")
                .build();

        Specification<User> specification = UserSpecification.getSpecification(request);

        assertNotNull(specification);

        Root<User> root = mock(Root.class);
        CriteriaQuery<?> query = mock(CriteriaQuery.class);
        CriteriaBuilder cb = mock(CriteriaBuilder.class);

        Predicate p = mock(Predicate.class);
        when(cb.and(p)).thenReturn(p);
    }

    @Test
    void testGetSpecificationWithAllFields() {
        SearchUserRequest request = SearchUserRequest.builder()
                .name("Agus")
                .email("agus@gmail.com")
                .address("Jl. Melati No. 3")
                .birthDate(LocalDate.of(1990, 1, 15))
                .role("CASHIER")
                .build();

        Specification<User> specification = UserSpecification.getSpecification(request);

        assertNotNull(specification);

        Root<User> root = mock(Root.class);
        CriteriaQuery<?> query = mock(CriteriaQuery.class);
        CriteriaBuilder cb = mock(CriteriaBuilder.class);

        Predicate p1 = mock(Predicate.class);
        Predicate p2 = mock(Predicate.class);
        Predicate p3 = mock(Predicate.class);
        Predicate p4 = mock(Predicate.class);
        Predicate p5 = mock(Predicate.class);

        when(cb.like(any(), anyString())).thenReturn(p1, p2, p3);
        when(cb.equal(root.get("birthDate"), request.getBirthDate())).thenReturn(p4);
        when(cb.and(p1, p2, p3, p4, p5)).thenReturn(p4);

    }

}
