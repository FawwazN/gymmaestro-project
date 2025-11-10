package com.gymmaestro.api.model.response;

import org.junit.jupiter.api.Test;

import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.*;

class SessionResponseTest {

    @Test
    void testSessionResponse() {
        SessionResponse sessionResponse = SessionResponse.builder()
                .id(1)
                .startTime(LocalTime.of(9, 0))
                .endTime(LocalTime.of(10, 0))
                .price(150000)
                .build();

        assertEquals(1, sessionResponse.getId());
        assertEquals(LocalTime.of(9, 0), sessionResponse.getStartTime());
        assertEquals(LocalTime.of(10, 0), sessionResponse.getEndTime());
        assertEquals(150000, sessionResponse.getPrice());
    }

    @Test
    void testAllArgsConstructor() {
        SessionResponse sessionResponse = new SessionResponse(1, LocalTime.of(9, 0), LocalTime.of(10, 0), 150000);

        assertEquals(1, sessionResponse.getId());
        assertEquals(LocalTime.of(9, 0), sessionResponse.getStartTime());
        assertEquals(LocalTime.of(10, 0), sessionResponse.getEndTime());
        assertEquals(150000, sessionResponse.getPrice());
    }
}