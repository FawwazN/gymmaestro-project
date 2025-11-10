package com.gymmaestro.api.entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import java.util.Date;

class ScheduleTest {

    @Test
    void testScheduleBuilder() {
        Trainer trainer = Trainer.builder()
                .id(1)
                .bio("Pelatih Ahli Fitness")
                .capacity(10)
                .createdAt(new Date())
                .build();

        Member member = Member.builder()
                .id(1)
                .joinDate(new Date())
                .expiredDate(new Date())
                .isActive(true)
                .build();

        Session session = Session.builder()
                .id(1)
                .startTime(java.time.LocalTime.of(8, 0))
                .endTime(java.time.LocalTime.of(9, 0))
                .price(100000)
                .createdAt(new Date())
                .build();

        Schedule schedule = Schedule.builder()
                .id(1)
                .member(member)
                .trainer(trainer)
                .session(session)
                .day("Senin")
                .status("Confirmed")
                .createdAt(new Date())
                .build();

        assertEquals(1, schedule.getId());
        assertEquals("Senin", schedule.getDay());
        assertEquals("Confirmed", schedule.getStatus());
        assertNotNull(schedule.getCreatedAt());
        assertEquals(trainer, schedule.getTrainer());
        assertEquals(member, schedule.getMember());
        assertEquals(session, schedule.getSession());
    }
}
