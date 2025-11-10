package com.gymmaestro.api.entity;

import org.junit.jupiter.api.Test;

import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

class ReservationTest {

    @Test
    void testReservationBuilder() throws Exception {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Date createdAt = sdf.parse("2025-04-26 08:00:00");

        User user = User.builder()
                .id("user-789")
                .name("Rizky Ramadhan")
                .email("rizky@example.com")
                .password("rahasia123")
                .birthDate(LocalDate.of(1998, 5, 20))
                .address("Jl. Malioboro No. 10, Yogyakarta")
                .imageUrl("https://example.com/foto/rizky.jpg")
                .build();

        Reservation reservation = Reservation.builder()
                .id(10)
                .user(user)
                .date(LocalDate.of(2025, 5, 1))
                .status("Terkonfirmasi")
                .createdAt(createdAt)
                .build();

        assertEquals(10, reservation.getId());
        assertEquals(user, reservation.getUser());
        assertEquals(LocalDate.of(2025, 5, 1), reservation.getDate());
        assertEquals("Terkonfirmasi", reservation.getStatus());
        assertEquals(createdAt, reservation.getCreatedAt());
    }
}
