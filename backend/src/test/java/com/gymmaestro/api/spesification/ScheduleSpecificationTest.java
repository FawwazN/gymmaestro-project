package com.gymmaestro.api.spesification;

import com.gymmaestro.api.entity.Schedule;
import com.gymmaestro.api.model.request.SearchScheduleRequest;
import jakarta.persistence.criteria.*;
import org.junit.jupiter.api.Test;
import org.springframework.data.jpa.domain.Specification;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ScheduleSpecificationTest {

    @Test
    void getSpecification_withAllFields() {
        SearchScheduleRequest request = SearchScheduleRequest.builder()
                .id_member(1)
                .id_trainer(2)
                .day("Monday")
                .status("active")
                .build();

        Specification<Schedule> specification = ScheduleSpecification.getSpecification(request);

        Root<Schedule> root = mock(Root.class);
        CriteriaQuery<?> query = mock(CriteriaQuery.class);
        CriteriaBuilder cb = mock(CriteriaBuilder.class);

        Path<Object> dayPath = mock(Path.class);
        Path<Object> statusPath = mock(Path.class);
        Path<Object> memberIdPath = mock(Path.class);
        Path<Object> trainerIdPath = mock(Path.class);

        From<Object, Object> memberJoin = mock(From.class);
        From<Object, Object> trainerJoin = mock(From.class);

        Predicate memberPredicate = mock(Predicate.class);
        Predicate trainerPredicate = mock(Predicate.class);
        Predicate dayPredicate = mock(Predicate.class);
        Predicate statusPredicate = mock(Predicate.class);

        when(root.get("member")).thenReturn(memberJoin);
        when(memberJoin.get("id")).thenReturn(memberIdPath);
        when(cb.equal(memberIdPath, 1)).thenReturn(memberPredicate);

        when(root.get("trainer")).thenReturn(trainerJoin);
        when(trainerJoin.get("id")).thenReturn(trainerIdPath);
        when(cb.equal(trainerIdPath, 2)).thenReturn(trainerPredicate);

        when(root.get("day")).thenReturn(dayPath);
        when(cb.equal(dayPath, "monday")).thenReturn(dayPredicate);

        when(root.get("status")).thenReturn(statusPath);
        when(cb.equal(statusPath, "active")).thenReturn(statusPredicate);

        when(cb.and(any(Predicate[].class))).thenReturn(mock(Predicate.class));

        assertNotNull(specification.toPredicate(root, query, cb));
    }

    @Test
    void getSpecification_withoutIdMember() {
        SearchScheduleRequest request = SearchScheduleRequest.builder()
                .id_member(null)
                .id_trainer(2)
                .day("Monday")
                .status("active")
                .build();

        Specification<Schedule> specification = ScheduleSpecification.getSpecification(request);

        Root<Schedule> root = mock(Root.class);
        CriteriaQuery<?> query = mock(CriteriaQuery.class);
        CriteriaBuilder cb = mock(CriteriaBuilder.class);

        Path<Object> dayPath = mock(Path.class);
        Path<Object> statusPath = mock(Path.class);
        Path<Object> trainerIdPath = mock(Path.class);

        From<Object, Object> trainerJoin = mock(From.class);

        Predicate trainerPredicate = mock(Predicate.class);
        Predicate dayPredicate = mock(Predicate.class);
        Predicate statusPredicate = mock(Predicate.class);

        when(root.get("trainer")).thenReturn(trainerJoin);
        when(trainerJoin.get("id")).thenReturn(trainerIdPath);
        when(cb.equal(trainerIdPath, 2)).thenReturn(trainerPredicate);

        when(root.get("day")).thenReturn(dayPath);
        when(cb.equal(dayPath, "monday")).thenReturn(dayPredicate);

        when(root.get("status")).thenReturn(statusPath);
        when(cb.equal(statusPath, "active")).thenReturn(statusPredicate);

        when(cb.and(any(Predicate[].class))).thenReturn(mock(Predicate.class));

        assertNotNull(specification.toPredicate(root, query, cb));
    }

    @Test
    void getSpecification_withoutIdTrainer() {
        SearchScheduleRequest request = SearchScheduleRequest.builder()
                .id_member(1)
                .id_trainer(null)
                .day("Monday")
                .status("active")
                .build();

        Specification<Schedule> specification = ScheduleSpecification.getSpecification(request);

        Root<Schedule> root = mock(Root.class);
        CriteriaQuery<?> query = mock(CriteriaQuery.class);
        CriteriaBuilder cb = mock(CriteriaBuilder.class);

        Path<Object> dayPath = mock(Path.class);
        Path<Object> statusPath = mock(Path.class);
        Path<Object> memberIdPath = mock(Path.class);

        From<Object, Object> memberJoin = mock(From.class);

        Predicate memberPredicate = mock(Predicate.class);
        Predicate dayPredicate = mock(Predicate.class);
        Predicate statusPredicate = mock(Predicate.class);

        when(root.get("member")).thenReturn(memberJoin);
        when(memberJoin.get("id")).thenReturn(memberIdPath);
        when(cb.equal(memberIdPath, 1)).thenReturn(memberPredicate);

        when(root.get("day")).thenReturn(dayPath);
        when(cb.equal(dayPath, "monday")).thenReturn(dayPredicate);

        when(root.get("status")).thenReturn(statusPath);
        when(cb.equal(statusPath, "active")).thenReturn(statusPredicate);

        when(cb.and(any(Predicate[].class))).thenReturn(mock(Predicate.class));

        assertNotNull(specification.toPredicate(root, query, cb));
    }

    @Test
    void getSpecification_withoutDay() {
        SearchScheduleRequest request = SearchScheduleRequest.builder()
                .id_member(1)
                .id_trainer(2)
                .day(null)
                .status("active")
                .build();

        Specification<Schedule> specification = ScheduleSpecification.getSpecification(request);

        Root<Schedule> root = mock(Root.class);
        CriteriaQuery<?> query = mock(CriteriaQuery.class);
        CriteriaBuilder cb = mock(CriteriaBuilder.class);

        Path<Object> statusPath = mock(Path.class);
        Path<Object> memberIdPath = mock(Path.class);
        Path<Object> trainerIdPath = mock(Path.class);

        From<Object, Object> memberJoin = mock(From.class);
        From<Object, Object> trainerJoin = mock(From.class);

        Predicate memberPredicate = mock(Predicate.class);
        Predicate trainerPredicate = mock(Predicate.class);
        Predicate statusPredicate = mock(Predicate.class);

        when(root.get("member")).thenReturn(memberJoin);
        when(memberJoin.get("id")).thenReturn(memberIdPath);
        when(cb.equal(memberIdPath, 1)).thenReturn(memberPredicate);

        when(root.get("trainer")).thenReturn(trainerJoin);
        when(trainerJoin.get("id")).thenReturn(trainerIdPath);
        when(cb.equal(trainerIdPath, 2)).thenReturn(trainerPredicate);

        when(root.get("status")).thenReturn(statusPath);
        when(cb.equal(statusPath, "active")).thenReturn(statusPredicate);

        when(cb.and(any(Predicate[].class))).thenReturn(mock(Predicate.class));

        assertNotNull(specification.toPredicate(root, query, cb));
    }

    @Test
    void getSpecification_withoutStatus() {
        SearchScheduleRequest request = SearchScheduleRequest.builder()
                .id_member(1)
                .id_trainer(2)
                .day("Monday")
                .status(null)
                .build();

        Specification<Schedule> specification = ScheduleSpecification.getSpecification(request);

        Root<Schedule> root = mock(Root.class);
        CriteriaQuery<?> query = mock(CriteriaQuery.class);
        CriteriaBuilder cb = mock(CriteriaBuilder.class);

        Path<Object> dayPath = mock(Path.class);
        Path<Object> memberIdPath = mock(Path.class);
        Path<Object> trainerIdPath = mock(Path.class);

        From<Object, Object> memberJoin = mock(From.class);
        From<Object, Object> trainerJoin = mock(From.class);

        Predicate memberPredicate = mock(Predicate.class);
        Predicate trainerPredicate = mock(Predicate.class);
        Predicate dayPredicate = mock(Predicate.class);

        when(root.get("member")).thenReturn(memberJoin);
        when(memberJoin.get("id")).thenReturn(memberIdPath);
        when(cb.equal(memberIdPath, 1)).thenReturn(memberPredicate);

        when(root.get("trainer")).thenReturn(trainerJoin);
        when(trainerJoin.get("id")).thenReturn(trainerIdPath);
        when(cb.equal(trainerIdPath, 2)).thenReturn(trainerPredicate);

        when(root.get("day")).thenReturn(dayPath);
        when(cb.equal(dayPath, "monday")).thenReturn(dayPredicate);

        when(cb.and(any(Predicate[].class))).thenReturn(mock(Predicate.class));

        assertNotNull(specification.toPredicate(root, query, cb));
    }

    @Test
    void getSpecification_withEmptyRequest() {
        SearchScheduleRequest request = SearchScheduleRequest.builder()
                .id_member(null)
                .id_trainer(null)
                .day(null)
                .status(null)
                .build();

        Specification<Schedule> specification = ScheduleSpecification.getSpecification(request);

        Root<Schedule> root = mock(Root.class);
        CriteriaQuery<?> query = mock(CriteriaQuery.class);
        CriteriaBuilder cb = mock(CriteriaBuilder.class);

        when(cb.and(any(Predicate[].class))).thenReturn(mock(Predicate.class));

        assertNotNull(specification.toPredicate(root, query, cb));
    }
}
