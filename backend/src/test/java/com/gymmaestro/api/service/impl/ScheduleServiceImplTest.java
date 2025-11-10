package com.gymmaestro.api.service.impl;

import com.gymmaestro.api.entity.*;
import com.gymmaestro.api.model.request.*;
import com.gymmaestro.api.model.response.ScheduleResponse;
import com.gymmaestro.api.repository.*;
import com.gymmaestro.api.spesification.ScheduleSpecification;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ScheduleServiceImplTest {

    @InjectMocks
    private ScheduleServiceImpl scheduleService;

    @Mock
    private ScheduleRepository scheduleRepository;
    @Mock
    private MemberRepository memberRepository;
    @Mock
    private TrainerRepository trainerRepository;
    @Mock
    private SessionRepository sessionRepository;

    private Member member;
    private Trainer trainer;
    private Session session;
    private Schedule schedule;

    @BeforeEach
    void setup() {
        member = Member.builder().id(1).user(User.builder().name("Member A").build()).build();
        trainer = Trainer.builder().id(2).user(User.builder().name("Trainer A").build()).capacity(5).build();
        session = Session.builder().id(3).startTime(LocalTime.of(9, 0)).endTime(LocalTime.of(10, 0)).build();
        schedule = Schedule.builder()
                .id(1).member(member).trainer(trainer).session(session)
                .day("Monday").status("Request Trainer").createdAt(new Date())
                .build();
    }

    @Test
    void testRequestCreateSchedule_success() {
        CreateScheduleRequest request = new CreateScheduleRequest(1, 2, null, null);
        when(memberRepository.findById(1)).thenReturn(Optional.of(member));
        when(trainerRepository.findById(2)).thenReturn(Optional.of(trainer));
        when(sessionRepository.findAll()).thenReturn(List.of(session));
        when(scheduleRepository.saveAndFlush(any())).thenAnswer(invocation -> {
            Schedule saved = invocation.getArgument(0);
            saved.setId(10);
            return saved;
        });

        ScheduleResponse response = scheduleService.requestCreateSchedule(request);

        assertEquals("Request Trainer", response.getStatus());
        assertNotNull(response.getId());
        assertEquals(1, response.getId_member());
        assertEquals(2, response.getId_trainer());
        assertEquals(3, response.getId_session());
    }

    @Test
    void testRequestCreateSchedule_memberNotFound() {
        CreateScheduleRequest request = new CreateScheduleRequest(1, 2, null, null);
        when(memberRepository.findById(1)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> scheduleService.requestCreateSchedule(request));
        verify(scheduleRepository, never()).saveAndFlush(any());
    }

    @Test
    void testRequestCreateSchedule_trainerNotFound() {
        CreateScheduleRequest request = new CreateScheduleRequest(1, 2, null, null);
        when(memberRepository.findById(1)).thenReturn(Optional.of(member));
        when(trainerRepository.findById(2)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> scheduleService.requestCreateSchedule(request));
        verify(scheduleRepository, never()).saveAndFlush(any());
    }

    @Test
    void testRequestCreateSchedule_noSessionsAvailable() {
        CreateScheduleRequest request = new CreateScheduleRequest(1, 2, null, null);
        when(memberRepository.findById(1)).thenReturn(Optional.of(member));
        when(trainerRepository.findById(2)).thenReturn(Optional.of(trainer));
        when(sessionRepository.findAll()).thenReturn(Collections.emptyList());

        assertThrows(RuntimeException.class, () -> scheduleService.requestCreateSchedule(request));
        verify(scheduleRepository, never()).saveAndFlush(any());
    }

    @Test
    void testApprovedMember_success() {
        when(scheduleRepository.findById(1)).thenReturn(Optional.of(schedule));
        when(trainerRepository.save(any())).thenReturn(trainer);
        when(sessionRepository.findAll()).thenReturn(List.of(session));
        when(scheduleRepository.saveAll(any())).thenAnswer(invocation -> invocation.getArgument(0));

        ScheduleResponse response = scheduleService.approvedMember(1);

        assertEquals("Approved Schedule by Trainer", response.getStatus());
        verify(trainerRepository, times(1)).save(trainer);
        verify(scheduleRepository, times(1)).delete(schedule);
        verify(scheduleRepository, times(1)).saveAll(any());
    }

    @Test
    void testApprovedMember_scheduleNotFound_noSchedules() {
        when(scheduleRepository.findById(1)).thenReturn(Optional.empty());
        when(scheduleRepository.findAll()).thenReturn(Collections.emptyList());

        assertThrows(RuntimeException.class, () -> scheduleService.approvedMember(1));
        verify(trainerRepository, never()).save(any());
        verify(scheduleRepository, never()).saveAll(any());
    }

    @Test
    void testApprovedMember_trainerCapacityFull() {
        trainer.setCapacity(0);
        when(scheduleRepository.findById(1)).thenReturn(Optional.of(schedule));

        assertThrows(RuntimeException.class, () -> scheduleService.approvedMember(1));
        verify(trainerRepository, never()).save(any());
        verify(scheduleRepository, never()).saveAll(any());
    }

    @Test
    void testApprovedMember_noSessionsAvailableToSchedule() {
        when(scheduleRepository.findById(1)).thenReturn(Optional.of(schedule));
        trainer.setCapacity(1);
        when(trainerRepository.save(any())).thenReturn(trainer);
        when(sessionRepository.findAll()).thenReturn(Collections.emptyList());
        ;

        assertThrows(RuntimeException.class, () -> scheduleService.approvedMember(1));
        verify(trainerRepository, times(1)).save(trainer);
        verify(scheduleRepository, times(1)).delete(schedule);
        verify(scheduleRepository, never()).saveAll(any());
    }

    @Test
    void testRequestSessionSchedule_success() {
        UpdateScheduleRequest request = new UpdateScheduleRequest(1, null, null, 3, "Tuesday");
        when(scheduleRepository.findById(1)).thenReturn(Optional.of(schedule));
        when(sessionRepository.findById(3)).thenReturn(Optional.of(session));
        when(scheduleRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        ScheduleResponse response = scheduleService.requestSessionSchedule(request);

        assertEquals("Request Schedule", response.getStatus());
        assertEquals("Tuesday", response.getDay());
        assertEquals(3, response.getId_session());
    }

    @Test
    void testRequestSessionSchedule_scheduleNotFound() {
        UpdateScheduleRequest request = new UpdateScheduleRequest(1, null, null, 3, "Tuesday");
        when(scheduleRepository.findById(1)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> scheduleService.requestSessionSchedule(request));
        verify(scheduleRepository, never()).save(any());
    }

    @Test
    void testRequestSessionSchedule_sessionNotFound() {
        UpdateScheduleRequest request = new UpdateScheduleRequest(1, null, null, 3, "Tuesday");
        when(scheduleRepository.findById(1)).thenReturn(Optional.of(schedule));
        when(sessionRepository.findById(3)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> scheduleService.requestSessionSchedule(request));
        verify(scheduleRepository, never()).save(any());
    }

    @Test
    void testApprovedSessionSchedule_success() {
        schedule.setStatus("Request Schedule");
        when(scheduleRepository.findById(1)).thenReturn(Optional.of(schedule));
        when(scheduleRepository.findByCreatedAt(schedule.getCreatedAt())).thenReturn(List.of(schedule));
        when(scheduleRepository.saveAndFlush(schedule)).thenReturn(schedule);

        ScheduleResponse response = scheduleService.approvedSessionSchedule(1);

        assertEquals("Approved", response.getStatus());
        verify(scheduleRepository, times(1)).saveAndFlush(schedule);
        verify(scheduleRepository, times(1)).findByCreatedAt(schedule.getCreatedAt());
    }

    @Test
    void testApprovedSessionSchedule_scheduleNotFound() {
        when(scheduleRepository.findById(1)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> scheduleService.approvedSessionSchedule(1));
        verify(scheduleRepository, never()).saveAndFlush(any());
        verify(scheduleRepository, never()).findByCreatedAt(any());
    }

    @Test
    void testApprovedSessionSchedule_scheduleConflict() {
        Schedule conflictingSchedule = Schedule.builder().id(2).member(member).trainer(trainer).session(session).day(schedule.getDay()).createdAt(new Date()).build();
        schedule.setStatus("Request Schedule");
        when(scheduleRepository.findById(1)).thenReturn(Optional.of(schedule));
        when(scheduleRepository.findAll()).thenReturn(List.of(conflictingSchedule));

        assertThrows(RuntimeException.class, () -> scheduleService.approvedSessionSchedule(1));
        verify(scheduleRepository, never()).saveAndFlush(any());
    }

    @Test
    void testRejectRequest_success() {
        when(scheduleRepository.findById(1)).thenReturn(Optional.of(schedule));
        when(scheduleRepository.saveAndFlush(schedule)).thenReturn(schedule);

        ScheduleResponse response = scheduleService.rejectRequest(1);

        assertEquals("Reject", response.getStatus());
        verify(scheduleRepository, times(1)).saveAndFlush(schedule);
    }

    @Test
    void testRejectRequest_scheduleNotFound() {
        when(scheduleRepository.findById(1)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> scheduleService.rejectRequest(1));
        verify(scheduleRepository, never()).saveAndFlush(any());
    }

    @Test
    void testUpdate_success() {
        UpdateScheduleRequest request = new UpdateScheduleRequest(1, 1, 2, 3, "Wednesday");

        Member newMember = Member.builder().id(1).user(User.builder().name("Member B").build()).build();
        Trainer newTrainer = Trainer.builder().id(2).user(User.builder().name("Trainer B").build()).capacity(5).build();
        Session newSession = Session.builder().id(3).startTime(LocalTime.of(10, 0)).endTime(LocalTime.of(11, 0)).build();

        when(scheduleRepository.findById(1)).thenReturn(Optional.of(schedule));
        when(memberRepository.findById(1)).thenReturn(Optional.of(newMember));
        when(trainerRepository.findById(2)).thenReturn(Optional.of(newTrainer));
        when(sessionRepository.findById(3)).thenReturn(Optional.of(newSession));
        when(scheduleRepository.findAll()).thenReturn(Collections.emptyList());
        when(scheduleRepository.save(any())).thenReturn(schedule);

        ScheduleResponse response = scheduleService.update(request);

        assertEquals("Approved", response.getStatus());
        assertEquals("Wednesday", response.getDay());
        verify(scheduleRepository, times(1)).save(schedule);
    }

    @Test
    void testUpdate_scheduleNotFound() {
        UpdateScheduleRequest request = new UpdateScheduleRequest(1, 1, 2, 3, "Wednesday");
        when(scheduleRepository.findById(1)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> scheduleService.update(request));
        verify(scheduleRepository, never()).save(any());
    }

    @Test
    void testUpdate_memberNotFound() {
        UpdateScheduleRequest request = new UpdateScheduleRequest(1, 1, 2, 3, "Wednesday");
        when(scheduleRepository.findById(1)).thenReturn(Optional.of(schedule));
        when(memberRepository.findById(1)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> scheduleService.update(request));
        verify(scheduleRepository, never()).save(any());
    }

    @Test
    void testUpdate_trainerNotFound() {
        UpdateScheduleRequest request = new UpdateScheduleRequest(1, 1, 2, 3, "Wednesday");
        when(scheduleRepository.findById(1)).thenReturn(Optional.of(schedule));
        when(memberRepository.findById(1)).thenReturn(Optional.of(member));
        when(trainerRepository.findById(2)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> scheduleService.update(request));
        verify(scheduleRepository, never()).save(any());
    }

    @Test
    void testUpdate_sessionNotFound() {
        UpdateScheduleRequest request = new UpdateScheduleRequest(1, 1, 2, 3, "Wednesday");
        when(scheduleRepository.findById(1)).thenReturn(Optional.of(schedule));
        when(memberRepository.findById(1)).thenReturn(Optional.of(member));
        when(trainerRepository.findById(2)).thenReturn(Optional.of(trainer));
        when(sessionRepository.findById(3)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> scheduleService.update(request));
        verify(scheduleRepository, never()).save(any());
    }

    @Test
    void testUpdate_scheduleConflict() {
        UpdateScheduleRequest request = new UpdateScheduleRequest(1, 2, 2, 3, "Wednesday");
        Schedule conflictingSchedule = Schedule.builder().id(2).member(member).trainer(trainer).session(session).day("Wednesday").createdAt(new Date()).build();

        when(scheduleRepository.findById(1)).thenReturn(Optional.of(schedule));
        when(scheduleRepository.findAll()).thenReturn(List.of(conflictingSchedule));

        assertThrows(RuntimeException.class, () -> scheduleService.update(request));
        verify(scheduleRepository, never()).save(any());
    }

    @Test
    void testDelete_success() {
        when(scheduleRepository.findById(1)).thenReturn(Optional.of(schedule));

        assertDoesNotThrow(() -> scheduleService.delete(1));
        verify(scheduleRepository, times(1)).delete(schedule);
    }

    @Test
    void testDelete_scheduleNotFound() {
        when(scheduleRepository.findById(1)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> scheduleService.delete(1));
    }

    @Test
    void testGetById_success() {
        when(scheduleRepository.findById(1)).thenReturn(Optional.of(schedule));

        ScheduleResponse response = scheduleService.getById(1);

        assertEquals(1, response.getId());
        assertEquals("Member A", response.getMember_name());
    }

    @Test
    void testGetById_scheduleNotFound() {
        when(scheduleRepository.findById(1)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> scheduleService.getById(1));
    }

    @Test
    void testCreateSchedule_success() {
        CreateScheduleRequest request = new CreateScheduleRequest(1, 2, 3, "Friday");

        when(memberRepository.findById(1)).thenReturn(Optional.of(member));
        when(trainerRepository.findById(2)).thenReturn(Optional.of(trainer));
        when(sessionRepository.findById(3)).thenReturn(Optional.of(session));
        when(scheduleRepository.findAll()).thenReturn(Collections.emptyList());
        when(scheduleRepository.save(any(Schedule.class))).thenAnswer(invocation -> {
            Schedule saved = invocation.getArgument(0);
            saved.setId(10);
            return saved;
        });

        ScheduleResponse response = scheduleService.createSchedule(request);

        assertEquals("Approved", response.getStatus());
        assertEquals("Friday", response.getDay());
        assertNotNull(response.getId());
        assertEquals(1, response.getId_member());
        assertEquals(2, response.getId_trainer());
        assertEquals(3, response.getId_session());
    }

    @Test
    void testCreateSchedule_memberNotFound() {
        CreateScheduleRequest request = new CreateScheduleRequest(1, 2, 3, "Friday");
        when(memberRepository.findById(1)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> scheduleService.createSchedule(request));
        verify(scheduleRepository, never()).save(any());
    }
}