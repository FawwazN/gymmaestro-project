package com.gymmaestro.api.model.request;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PresenceRequestTest {

    @Test
    void testPresenceRequest() {
        PresenceRequest presenceRequest = new PresenceRequest();
        presenceRequest.setId_member(101);

        assertEquals(101, presenceRequest.getId_member());
    }

    @Test
    void testPresenceRequestWithBuilder() {
        PresenceRequest presenceRequest = PresenceRequest.builder()
                .id_member(102)
                .build();

        assertEquals(102, presenceRequest.getId_member());
    }

    @Test
    void testBuilder() {
        PresenceRequest presenceRequest = PresenceRequest.builder()
                .id_member(103)
                .build();

        assertEquals(103, presenceRequest.getId_member());
    }
}
