package com.gymmaestro.api.model.response;

import org.junit.jupiter.api.Test;

import java.time.LocalTime;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

class ScheduleResponseTest {

    @Test
    void testScheduleResponse() {
        Date createdAt = new Date();
        ScheduleResponse scheduleResponse = ScheduleResponse.builder()
                .id(1)
                .id_member(101)
                .member_name("Andi Prasetya")
                .id_trainer(202)
                .trainer_name("Siti Rahmawati")
                .id_session(303)
                .startTime(LocalTime.of(10, 30))
                .endTime(LocalTime.of(12, 00))
                .day("Senin")
                .status("Aktif")
                .createdAt(createdAt)
                .build();

        assertEquals(1, scheduleResponse.getId());
        assertEquals(101, scheduleResponse.getId_member());
        assertEquals("Andi Prasetya", scheduleResponse.getMember_name());
        assertEquals(202, scheduleResponse.getId_trainer());
        assertEquals("Siti Rahmawati", scheduleResponse.getTrainer_name());
        assertEquals(303, scheduleResponse.getId_session());
        assertEquals(LocalTime.of(10, 30), scheduleResponse.getStartTime());
        assertEquals(LocalTime.of(12, 0), scheduleResponse.getEndTime());
        assertEquals("Senin", scheduleResponse.getDay());
        assertEquals("Aktif", scheduleResponse.getStatus());
        assertNotNull(scheduleResponse.getCreatedAt());
    }

    @Test
    void testAllArgsConstructor() {
        Date createdAt = new Date();
        ScheduleResponse scheduleResponse = new ScheduleResponse(1, 101, "Andi Prasetya", 202, "Siti Rahmawati", 303, LocalTime.of(10, 30), LocalTime.of(12, 00), "Senin", "Aktif", createdAt);

        assertEquals(1, scheduleResponse.getId());
        assertEquals(101, scheduleResponse.getId_member());
        assertEquals("Andi Prasetya", scheduleResponse.getMember_name());
        assertEquals(202, scheduleResponse.getId_trainer());
        assertEquals("Siti Rahmawati", scheduleResponse.getTrainer_name());
        assertEquals(303, scheduleResponse.getId_session());
        assertEquals(LocalTime.of(10, 30), scheduleResponse.getStartTime());
        assertEquals(LocalTime.of(12, 0), scheduleResponse.getEndTime());
        assertEquals("Senin", scheduleResponse.getDay());
        assertEquals("Aktif", scheduleResponse.getStatus());
        assertNotNull(scheduleResponse.getCreatedAt());
    }
}