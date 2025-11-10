package com.gymmaestro.api.model.response;

import org.junit.jupiter.api.Test;

import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

class PresenceResponseTest {

    @Test
    void testPresenceResponse() {
        Date presenceDate = new Date();

        PresenceResponse presenceResponse = PresenceResponse.builder()
                .id_member(1)
                .name("Budi Santoso")
                .presenceDate(presenceDate)
                .build();

        assertEquals(1, presenceResponse.getId_member());
        assertEquals("Budi Santoso", presenceResponse.getName());
        assertEquals(presenceDate, presenceResponse.getPresenceDate());
    }

    @Test
    void testBuilder() {
        Date presenceDate = new Date();

        PresenceResponse presenceResponse = PresenceResponse.builder()
                .id_member(2)
                .name("Joko Widodo")
                .presenceDate(presenceDate)
                .build();

        assertEquals(2, presenceResponse.getId_member());
        assertEquals("Joko Widodo", presenceResponse.getName());
        assertEquals(presenceDate, presenceResponse.getPresenceDate());
    }

    @Test
    void testNoArgsConstructor() {
        PresenceResponse presenceResponse = new PresenceResponse();
        assertNull(presenceResponse.getId_member());
        assertNull(presenceResponse.getName());
        assertNull(presenceResponse.getPresenceDate());
    }

    @Test
    void testAllArgsConstructor() {
        Date presenceDate = new Date();
        PresenceResponse presenceResponse = new PresenceResponse(3, "Andi Pratama", presenceDate);

        assertEquals(3, presenceResponse.getId_member());
        assertEquals("Andi Pratama", presenceResponse.getName());
        assertEquals(presenceDate, presenceResponse.getPresenceDate());
    }
}
