package com.gymmaestro.api.model.request;

import org.junit.jupiter.api.Test;

import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.*;

class SearchSessionRequestTest {

    @Test
    void testSearchSessionRequest() {
        LocalTime mulai = LocalTime.of(7, 0);
        LocalTime selesai = LocalTime.of(9, 0);

        SearchSessionRequest request = SearchSessionRequest.builder()
                .page(1)
                .size(15)
                .sortBy("price")
                .direction("desc")
                .startTime(mulai)
                .endTime(selesai)
                .price(75000)
                .build();

        assertEquals(1, request.getPage());
        assertEquals(15, request.getSize());
        assertEquals("price", request.getSortBy());
        assertEquals("desc", request.getDirection());
        assertEquals(mulai, request.getStartTime());
        assertEquals(selesai, request.getEndTime());
        assertEquals(75000, request.getPrice());
    }

    @Test
    void testBuilder() {
        LocalTime mulai = LocalTime.of(8, 0);
        LocalTime selesai = LocalTime.of(10, 0);

        SearchSessionRequest request = SearchSessionRequest.builder()
                .page(2)
                .size(20)
                .sortBy("startTime")
                .direction("asc")
                .startTime(mulai)
                .endTime(selesai)
                .price(80000)
                .build();

        assertEquals(2, request.getPage());
        assertEquals(20, request.getSize());
        assertEquals("startTime", request.getSortBy());
        assertEquals("asc", request.getDirection());
        assertEquals(mulai, request.getStartTime());
        assertEquals(selesai, request.getEndTime());
        assertEquals(80000, request.getPrice());
    }
}
