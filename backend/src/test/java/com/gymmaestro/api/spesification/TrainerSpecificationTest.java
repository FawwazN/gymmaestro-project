package com.gymmaestro.api.spesification;

import com.gymmaestro.api.entity.Trainer;
import com.gymmaestro.api.model.request.SearchTrainerRequest;
import jakarta.persistence.criteria.*;
import org.junit.jupiter.api.Test;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TrainerSpecificationTest {

    @Test
    void getSpecification() {
        SearchTrainerRequest request = SearchTrainerRequest.builder()
                .name("john")
                .email("john@example.com")
                .address("street")
                .birthDate(LocalDate.of(1990, 1, 1))
                .capacity(10)
                .id_user("123")
                .build();

        Specification<Trainer> specification = TrainerSpecification.getSpecification(request);

        Root<Trainer> root = mock(Root.class);
        CriteriaQuery<?> query = mock(CriteriaQuery.class);
        CriteriaBuilder cb = mock(CriteriaBuilder.class);

        Path namePath = mock(Path.class);
        Path emailPath = mock(Path.class);
        Path addressPath = mock(Path.class);
        Path<Object> birthDatePath = mock(Path.class);
        Path<Object> capacityPath = mock(Path.class);
        Path<Object> userPath = mock(Path.class);
        Path<Object> idUserPath = mock(Path.class);

        Predicate namePredicate = mock(Predicate.class);
        Predicate emailPredicate = mock(Predicate.class);
        Predicate addressPredicate = mock(Predicate.class);
        Predicate birthDatePredicate = mock(Predicate.class);
        Predicate capacityPredicate = mock(Predicate.class);
        Predicate idUserPredicate = mock(Predicate.class);

        when(root.get("user")).thenReturn(userPath);

        when(userPath.get("name")).thenReturn(namePath);
        when(cb.like(cb.lower(namePath), "%" + request.getName().toLowerCase() + "%")).thenReturn(namePredicate);

        when(userPath.get("email")).thenReturn(emailPath);
        when(cb.like(cb.lower(emailPath), "%" + request.getEmail().toLowerCase() + "%")).thenReturn(emailPredicate);

        when(userPath.get("address")).thenReturn(addressPath);
        when(cb.like(cb.lower(addressPath), "%" + request.getAddress().toLowerCase() + "%")).thenReturn(addressPredicate);

        when(userPath.get("birthDate")).thenReturn(birthDatePath);
        when(cb.equal(birthDatePath, request.getBirthDate())).thenReturn(birthDatePredicate);

        when(root.get("capacity")).thenReturn(capacityPath);
        when(cb.equal(capacityPath, request.getCapacity())).thenReturn(capacityPredicate);

        when(userPath.get("id")).thenReturn(idUserPath);
        when(cb.equal(idUserPath, request.getId_user())).thenReturn(idUserPredicate);

        when(cb.and(any(Predicate[].class))).thenReturn(mock(Predicate.class));

        assertNotNull(specification.toPredicate(root, query, cb));
    }
}
