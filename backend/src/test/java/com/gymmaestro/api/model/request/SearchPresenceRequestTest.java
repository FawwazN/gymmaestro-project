package com.gymmaestro.api.model.request;

import org.junit.jupiter.api.Test;

import java.util.Calendar;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

class SearchPresenceRequestTest {

    @Test
    void testSearchPresenceRequest() {
        Calendar calendar = Calendar.getInstance();
        calendar.set(2024, Calendar.APRIL, 26);
        Date tanggalHadir = calendar.getTime();

        SearchPresenceRequest request = SearchPresenceRequest.builder()
                .page(1)
                .size(20)
                .sortBy("name")
                .direction("desc")
                .name("Dewi Lestari")
                .presenceDate(tanggalHadir)
                .build();

        assertEquals(1, request.getPage());
        assertEquals(20, request.getSize());
        assertEquals("name", request.getSortBy());
        assertEquals("desc", request.getDirection());
        assertEquals("Dewi Lestari", request.getName());
        assertEquals(tanggalHadir, request.getPresenceDate());
    }

    @Test
    void testBuilder() {
        Calendar calendar = Calendar.getInstance();
        calendar.set(2023, Calendar.MARCH, 15);
        Date tanggalHadir = calendar.getTime();

        SearchPresenceRequest request = SearchPresenceRequest.builder()
                .page(2)
                .size(10)
                .sortBy("date")
                .direction("asc")
                .name("Rina Suryani")
                .presenceDate(tanggalHadir)
                .build();

        assertEquals(2, request.getPage());
        assertEquals(10, request.getSize());
        assertEquals("date", request.getSortBy());
        assertEquals("asc", request.getDirection());
        assertEquals("Rina Suryani", request.getName());
        assertEquals(tanggalHadir, request.getPresenceDate());
    }
}
