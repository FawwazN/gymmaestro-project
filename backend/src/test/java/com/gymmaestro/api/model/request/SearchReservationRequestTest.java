package com.gymmaestro.api.model.request;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class SearchReservationRequestTest {

    @Test
    void testSearchReservationRequest() {
        LocalDate tanggalReservasi = LocalDate.of(2024, 5, 1);

        SearchReservationRequest request = SearchReservationRequest.builder()
                .page(1)
                .size(15)
                .sortBy("userName")
                .direction("desc")
                .userName("Rizky Ramadhan")
                .date(tanggalReservasi)
                .build();

        assertEquals(1, request.getPage());
        assertEquals(15, request.getSize());
        assertEquals("userName", request.getSortBy());
        assertEquals("desc", request.getDirection());
        assertEquals("Rizky Ramadhan", request.getUserName());
        assertEquals(tanggalReservasi, request.getDate());
    }

    @Test
    void testBuilder() {
        LocalDate tanggalReservasi = LocalDate.of(2024, 6, 1);

        SearchReservationRequest request = SearchReservationRequest.builder()
                .page(2)
                .size(20)
                .sortBy("reservationCode")
                .direction("asc")
                .reservationCode("RES12345")
                .date(tanggalReservasi)
                .build();

        assertEquals(2, request.getPage());
        assertEquals(20, request.getSize());
        assertEquals("reservationCode", request.getSortBy());
        assertEquals("asc", request.getDirection());
        assertEquals("RES12345", request.getReservationCode());
        assertEquals(tanggalReservasi, request.getDate());
    }
}
