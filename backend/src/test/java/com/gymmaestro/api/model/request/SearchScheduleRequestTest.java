package com.gymmaestro.api.model.request;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SearchScheduleRequestTest {

    @Test
    void testSearchScheduleRequest() {
        SearchScheduleRequest request = SearchScheduleRequest.builder()
                .page(1)
                .size(10)
                .sortBy("day")
                .direction("asc")
                .id_member(101)
                .id_trainer(202)
                .day("Senin")
                .status("Aktif")
                .build();

        assertEquals(1, request.getPage());
        assertEquals(10, request.getSize());
        assertEquals("day", request.getSortBy());
        assertEquals("asc", request.getDirection());
        assertEquals(101, request.getId_member());
        assertEquals(202, request.getId_trainer());
        assertEquals("Senin", request.getDay());
        assertEquals("Aktif", request.getStatus());
    }

    @Test
    void testBuilder() {
        SearchScheduleRequest request = SearchScheduleRequest.builder()
                .page(2)
                .size(20)
                .sortBy("status")
                .direction("desc")
                .id_member(103)
                .id_trainer(204)
                .day("Selasa")
                .status("Non-Aktif")
                .build();

        assertEquals(2, request.getPage());
        assertEquals(20, request.getSize());
        assertEquals("status", request.getSortBy());
        assertEquals("desc", request.getDirection());
        assertEquals(103, request.getId_member());
        assertEquals(204, request.getId_trainer());
        assertEquals("Selasa", request.getDay());
        assertEquals("Non-Aktif", request.getStatus());
    }
}
