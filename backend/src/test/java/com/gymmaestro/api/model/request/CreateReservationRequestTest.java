package com.gymmaestro.api.model.request;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

class CreateReservationRequestTest {

    @Test
    void testCreateReservationRequest() {
        CreateReservationRequest createReservationRequest = CreateReservationRequest.builder()
                .id_user("user789")
                .id_sessions(Arrays.asList(1, 2, 3))
                .date(LocalDate.of(2025, 5, 1))
                .id_promo(2)
                .id_cashier("cashier001")
                .overall_total(BigDecimal.valueOf(500000))
                .payment_total(BigDecimal.valueOf(450000))
                .id_online_payment("online456")
                .build();

        assertEquals("user789", createReservationRequest.getId_user());
        assertEquals(Arrays.asList(1, 2, 3), createReservationRequest.getId_sessions());
        assertEquals(LocalDate.of(2025, 5, 1), createReservationRequest.getDate());
        assertEquals(2, createReservationRequest.getId_promo());
        assertEquals("cashier001", createReservationRequest.getId_cashier());
        assertEquals(BigDecimal.valueOf(500000), createReservationRequest.getOverall_total());
        assertEquals(BigDecimal.valueOf(450000), createReservationRequest.getPayment_total());
        assertEquals("online456", createReservationRequest.getId_online_payment());
    }

    @Test
    void testBuilder() {
        CreateReservationRequest createReservationRequest = CreateReservationRequest.builder()
                .id_user("user789")
                .id_sessions(Arrays.asList(1, 2, 3))
                .date(LocalDate.of(2025, 5, 1))
                .id_promo(2)
                .id_cashier("cashier001")
                .overall_total(BigDecimal.valueOf(500000))
                .payment_total(BigDecimal.valueOf(450000))
                .id_online_payment("online456")
                .build();

        assertEquals("user789", createReservationRequest.getId_user());
        assertEquals(Arrays.asList(1, 2, 3), createReservationRequest.getId_sessions());
        assertEquals(LocalDate.of(2025, 5, 1), createReservationRequest.getDate());
        assertEquals(2, createReservationRequest.getId_promo());
        assertEquals("cashier001", createReservationRequest.getId_cashier());
        assertEquals(BigDecimal.valueOf(500000), createReservationRequest.getOverall_total());
        assertEquals(BigDecimal.valueOf(450000), createReservationRequest.getPayment_total());
        assertEquals("online456", createReservationRequest.getId_online_payment());
    }
}
