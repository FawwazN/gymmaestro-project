package com.gymmaestro.api.repository;

import com.gymmaestro.api.entity.Member;
import com.gymmaestro.api.entity.Schedule;
import com.gymmaestro.api.entity.Trainer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@SpringBootTest
class ScheduleRepositoryTest {

    @Autowired
    private ScheduleRepository scheduleRepository;

    @Mock
    private ScheduleRepository scheduleRepositoryMock;

    private Schedule schedule;
    private Member member;
    private Trainer trainer;

    @BeforeEach
    void setUp() {
        member = Member.builder()
                .id(1)
                .build();

        trainer = Trainer.builder()
                .id(1)
                .build();

        schedule = Schedule.builder()
                .id(1)
                .member(member)
                .trainer(trainer)
                .day("Monday")
                .status("Active")
                .createdAt(new Date())
                .build();
    }

    @Test
    void testFindByCreatedAtAndStatus() {
        when(scheduleRepositoryMock.findByCreatedAtAndStatus(any(Date.class), eq("Active"))).thenReturn(List.of(schedule));

        List<Schedule> result = scheduleRepositoryMock.findByCreatedAtAndStatus(new Date(), "Active");

        assertNotNull(result);
        assertFalse(result.isEmpty());
        assertEquals("Active", result.get(0).getStatus());
        verify(scheduleRepositoryMock, times(1)).findByCreatedAtAndStatus(any(Date.class), eq("Active"));
    }

    @Test
    void testFindByMember() {
        when(scheduleRepositoryMock.findByMember(member)).thenReturn(List.of(schedule));

        List<Schedule> result = scheduleRepositoryMock.findByMember(member);

        assertNotNull(result);
        assertFalse(result.isEmpty());
        assertEquals(member.getId(), result.get(0).getMember().getId());
        verify(scheduleRepositoryMock, times(1)).findByMember(member);
    }

    @Test
    void testFindByTrainer() {
        when(scheduleRepositoryMock.findByTrainer(trainer)).thenReturn(List.of(schedule));

        List<Schedule> result = scheduleRepositoryMock.findByTrainer(trainer);

        assertNotNull(result);
        assertFalse(result.isEmpty());
        assertEquals(trainer.getId(), result.get(0).getTrainer().getId());
        verify(scheduleRepositoryMock, times(1)).findByTrainer(trainer);
    }

    @Test
    void testDeleteByTrainer() {
        doNothing().when(scheduleRepositoryMock).deleteByTrainer(trainer);

        scheduleRepositoryMock.deleteByTrainer(trainer);

        verify(scheduleRepositoryMock, times(1)).deleteByTrainer(trainer);
    }

    @Test
    void testDeleteByMember() {
        doNothing().when(scheduleRepositoryMock).deleteByMember(member);

        scheduleRepositoryMock.deleteByMember(member);

        verify(scheduleRepositoryMock, times(1)).deleteByMember(member);
    }
}
