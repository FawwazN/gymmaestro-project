package com.gymmaestro.api.entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import java.time.LocalTime;
import java.util.Date;

class SessionTest {

    @Test
    void testSessionBuilder() {
        Session session = Session.builder()
                .id(1)
                .startTime(LocalTime.of(10, 0))
                .endTime(LocalTime.of(11, 0))
                .price(150000)
                .createdAt(new Date())
                .build();

        assertEquals(1, session.getId());
        assertEquals(LocalTime.of(10, 0), session.getStartTime());
        assertEquals(LocalTime.of(11, 0), session.getEndTime());
        assertEquals(150000, session.getPrice());
        assertNotNull(session.getCreatedAt());
    }
}
