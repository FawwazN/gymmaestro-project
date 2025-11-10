package com.gymmaestro.api.entity;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

class TransactionTest {

    @Test
    void testTransactionBuilder() {
        User user = User.builder()
                .id("abc123")
                .role(new Role(1, "Admin"))
                .name("Budi Santoso")
                .email("budi@example.com")
                .password("password123")
                .birthDate(LocalDate.of(1985, 7, 10))
                .address("Jl. Merdeka No. 10, Jakarta")
                .imageUrl("http://example.com/budi.jpg")
                .build();

        Member member = Member.builder()
                .id(1)
                .user(user)
                .joinDate(new Date())
                .expiredDate(new Date())
                .isActive(true)
                .build();

        Reservation reservation = Reservation.builder()
                .id(1)
                .user(user)
                .date(LocalDate.of(2025, 5, 20))
                .status("Confirmed")
                .createdAt(new Date())
                .build();

        Promo promo = Promo.builder()
                .id(1)
                .promoCode("PROMO20")
                .name("20% Off")
                .description("Get 20% off on your next purchase")
                .discount(BigDecimal.valueOf(20))
                .expiredDate(new Date())
                .createdAt(new Date())
                .build();

        Transaction transaction = Transaction.builder()
                .id(1)
                .member(member)
                .reservation(reservation)
                .promo(promo)
                .user(user)
                .overallTotal(BigDecimal.valueOf(500000))
                .paymentTotal(BigDecimal.valueOf(400000))
                .paymentMethod("Credit Card")
                .paymentStatus("Paid")
                .idOnlinePayment("XYZ12345")
                .createdAt(new Date())
                .updatedAt(new Date())
                .build();

        assertEquals(1, transaction.getId());
        assertEquals("Budi Santoso", transaction.getUser().getName());
        assertEquals(BigDecimal.valueOf(500000), transaction.getOverallTotal());
        assertEquals("Credit Card", transaction.getPaymentMethod());
        assertNotNull(transaction.getCreatedAt());
        assertNotNull(transaction.getUpdatedAt());
    }
}
