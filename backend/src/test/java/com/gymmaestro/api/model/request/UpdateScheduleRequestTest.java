package com.gymmaestro.api.model.request;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UpdateScheduleRequestTest {

    @Test
    void testUpdateScheduleRequest() {
        Integer id = 1;
        Integer idMember = 101;
        Integer idTrainer = 202;
        Integer idSession = 303;
        String day = "Senin";

        UpdateScheduleRequest request = UpdateScheduleRequest.builder()
                .id(id)
                .id_member(idMember)
                .id_trainer(idTrainer)
                .id_session(idSession)
                .day(day)
                .build();

        assertEquals(id, request.getId());
        assertEquals(idMember, request.getId_member());
        assertEquals(idTrainer, request.getId_trainer());
        assertEquals(idSession, request.getId_session());
        assertEquals(day, request.getDay());
    }

    @Test
    void testBuilder() {
        Integer id = 2;
        Integer idMember = 102;
        Integer idTrainer = 203;
        Integer idSession = 304;
        String day = "Selasa";

        UpdateScheduleRequest request = UpdateScheduleRequest.builder()
                .id(id)
                .id_member(idMember)
                .id_trainer(idTrainer)
                .id_session(idSession)
                .day(day)
                .build();

        assertEquals(id, request.getId());
        assertEquals(idMember, request.getId_member());
        assertEquals(idTrainer, request.getId_trainer());
        assertEquals(idSession, request.getId_session());
        assertEquals(day, request.getDay());
    }

    @Test
    void testNoArgsConstructor() {
        UpdateScheduleRequest request = new UpdateScheduleRequest();
        assertNull(request.getId());
        assertNull(request.getId_member());
        assertNull(request.getId_trainer());
        assertNull(request.getId_session());
        assertNull(request.getDay());
    }

    @Test
    void testAllArgsConstructor() {
        Integer id = 3;
        Integer idMember = 103;
        Integer idTrainer = 204;
        Integer idSession = 305;
        String day = "Rabu";

        UpdateScheduleRequest request = new UpdateScheduleRequest(id, idMember, idTrainer, idSession, day);

        assertEquals(id, request.getId());
        assertEquals(idMember, request.getId_member());
        assertEquals(idTrainer, request.getId_trainer());
        assertEquals(idSession, request.getId_session());
        assertEquals(day, request.getDay());
    }
}
