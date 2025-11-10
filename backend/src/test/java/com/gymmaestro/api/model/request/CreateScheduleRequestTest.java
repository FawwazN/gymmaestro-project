package com.gymmaestro.api.model.request;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CreateScheduleRequestTest {

    @Test
    void testCreateScheduleRequest() {
        CreateScheduleRequest createScheduleRequest = CreateScheduleRequest.builder()
                .id_member(1001)
                .id_trainer(201)
                .id_session(301)
                .day("Senin")
                .build();

        assertEquals(1001, createScheduleRequest.getId_member());
        assertEquals(201, createScheduleRequest.getId_trainer());
        assertEquals(301, createScheduleRequest.getId_session());
        assertEquals("Senin", createScheduleRequest.getDay());
    }

    @Test
    void testBuilder() {
        CreateScheduleRequest createScheduleRequest = CreateScheduleRequest.builder()
                .id_member(1001)
                .id_trainer(201)
                .id_session(301)
                .day("Senin")
                .build();

        assertEquals(1001, createScheduleRequest.getId_member());
        assertEquals(201, createScheduleRequest.getId_trainer());
        assertEquals(301, createScheduleRequest.getId_session());
        assertEquals("Senin", createScheduleRequest.getDay());
    }
}
