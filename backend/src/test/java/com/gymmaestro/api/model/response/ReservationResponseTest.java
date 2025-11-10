package com.gymmaestro.api.model.response;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ReservationResponseTest {

    @Test
    void testReservationResponse() {
        Date createdAt = new Date();
        TransactionDetailResponse transactionDetail = TransactionDetailResponse.builder()
                .id(1)
                .id_transaction(100)
                .id_session(5)
                .sub_total(new BigDecimal("100000"))
                .build();

        TransactionResponse transactionResponse = TransactionResponse.builder()
                .id(1)
                .createdAt(createdAt)
                .id_member(2)
                .id_reservation(3)
                .id_promo(4)
                .id_cashier("cashier1")
                .payment_method("Cash")
                .overall_total(new BigDecimal("100000"))
                .payment_total(new BigDecimal("100000"))
                .paymentStatus("Paid")
                .transactionDetail(List.of(transactionDetail))
                .build();

        ReservationResponse reservationResponse = ReservationResponse.builder()
                .id(1)
                .id_user("user1")
                .userName("Budi Santoso")
                .date(LocalDate.of(2025, 5, 20))
                .status("Confirmed")
                .transaction(transactionResponse)
                .build();

        assertEquals(1, reservationResponse.getId());
        assertEquals("user1", reservationResponse.getId_user());
        assertEquals("Budi Santoso", reservationResponse.getUserName());
        assertEquals(LocalDate.of(2025, 5, 20), reservationResponse.getDate());
        assertEquals("Confirmed", reservationResponse.getStatus());
        assertNotNull(reservationResponse.getTransaction());
        assertEquals(1, reservationResponse.getTransaction().getId());
    }

    @Test
    void testBuilder() {
        Date createdAt = new Date();
        TransactionDetailResponse transactionDetail = TransactionDetailResponse.builder()
                .id(2)
                .id_transaction(101)
                .id_session(6)
                .sub_total(new BigDecimal("200000"))
                .build();

        TransactionResponse transactionResponse = TransactionResponse.builder()
                .id(2)
                .createdAt(createdAt)
                .id_member(3)
                .id_reservation(4)
                .id_promo(5)
                .id_cashier("cashier2")
                .payment_method("Credit Card")
                .overall_total(new BigDecimal("200000"))
                .payment_total(new BigDecimal("200000"))
                .paymentStatus("Completed")
                .transactionDetail(List.of(transactionDetail))
                .build();

        ReservationResponse reservationResponse = ReservationResponse.builder()
                .id(2)
                .id_user("user2")
                .userName("Rudi Santoso")
                .date(LocalDate.of(2025, 6, 10))
                .status("Pending")
                .transaction(transactionResponse)
                .build();

        assertEquals(2, reservationResponse.getId());
        assertEquals("user2", reservationResponse.getId_user());
        assertEquals("Rudi Santoso", reservationResponse.getUserName());
        assertEquals(LocalDate.of(2025, 6, 10), reservationResponse.getDate());
        assertEquals("Pending", reservationResponse.getStatus());
        assertNotNull(reservationResponse.getTransaction());
        assertEquals(2, reservationResponse.getTransaction().getId());
    }

    @Test
    void testNoArgsConstructor() {
        ReservationResponse reservationResponse = new ReservationResponse();
        assertNull(reservationResponse.getId());
        assertNull(reservationResponse.getId_user());
        assertNull(reservationResponse.getUserName());
        assertNull(reservationResponse.getDate());
        assertNull(reservationResponse.getStatus());
        assertNull(reservationResponse.getTransaction());
    }

    @Test
    void testAllArgsConstructor() {
        Date createdAt = new Date();
        TransactionDetailResponse transactionDetail = TransactionDetailResponse.builder()
                .id(3)
                .id_transaction(102)
                .id_session(7)
                .sub_total(new BigDecimal("150000"))
                .build();

        TransactionResponse transactionResponse = new TransactionResponse(3, createdAt, 4, 5, 6, "cashier3", "Debit Card", new BigDecimal("150000"), new BigDecimal("150000"), "Completed", List.of(transactionDetail));

        ReservationResponse reservationResponse = new ReservationResponse(3, "user3", "user3", "Agus Santoso", LocalDate.of(2025, 7, 15), "Confirmed", transactionResponse);

        assertEquals(3, reservationResponse.getId());
        assertEquals("user3", reservationResponse.getId_user());
        assertEquals("Agus Santoso", reservationResponse.getUserName());
        assertEquals(LocalDate.of(2025, 7, 15), reservationResponse.getDate());
        assertEquals("Confirmed", reservationResponse.getStatus());
        assertNotNull(reservationResponse.getTransaction());
        assertEquals(3, reservationResponse.getTransaction().getId());
    }

}
