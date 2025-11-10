package com.gymmaestro.api.model.request;

import org.junit.jupiter.api.Test;

import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.*;

class SessionCreateRequestTest {

    @Test
    void testSessionCreateRequest() {
        LocalTime jamMulai = LocalTime.of(8, 0);
        LocalTime jamSelesai = LocalTime.of(10, 0);
        Integer harga = 75000;

        SessionCreateRequest request = SessionCreateRequest.builder()
                .startTime(jamMulai)
                .endTime(jamSelesai)
                .price(harga)
                .build();

        assertEquals(jamMulai, request.getStartTime());
        assertEquals(jamSelesai, request.getEndTime());
        assertEquals(harga, request.getPrice());
    }

    @Test
    void testBuilder() {
        LocalTime jamMulai = LocalTime.of(9, 30);
        LocalTime jamSelesai = LocalTime.of(11, 30);
        Integer harga = 85000;

        SessionCreateRequest request = SessionCreateRequest.builder()
                .startTime(jamMulai)
                .endTime(jamSelesai)
                .price(harga)
                .build();

        assertEquals(jamMulai, request.getStartTime());
        assertEquals(jamSelesai, request.getEndTime());
        assertEquals(harga, request.getPrice());
    }

    @Test
    void testNoArgsConstructor() {
        SessionCreateRequest request = new SessionCreateRequest();
        assertNull(request.getStartTime());
        assertNull(request.getEndTime());
        assertNull(request.getPrice());
    }

    @Test
    void testAllArgsConstructor() {
        LocalTime jamMulai = LocalTime.of(7, 0);
        LocalTime jamSelesai = LocalTime.of(9, 0);
        Integer harga = 70000;

        SessionCreateRequest request = new SessionCreateRequest(jamMulai, jamSelesai, harga);

        assertEquals(jamMulai, request.getStartTime());
        assertEquals(jamSelesai, request.getEndTime());
        assertEquals(harga, request.getPrice());
    }
}
