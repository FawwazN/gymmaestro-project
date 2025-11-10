package com.gymmaestro.api.entity;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

class TransactionDetailTest {

    @Test
    void testTransactionDetailBuilder() {
        User user = User.builder()
                .id("xyz123")
                .role(new Role(1, "Cashier"))
                .name("Andi Pratama")
                .email("andi@example.com")
                .password("password123")
                .birthDate(LocalDate.of(1990, 5, 15))
                .address("Jl. Raya No. 5, Bandung")
                .imageUrl("http://example.com/andi.jpg")
                .build();

        Member member = Member.builder()
                .id(2)
                .user(user)
                .joinDate(new Date())
                .expiredDate(new Date())
                .isActive(true)
                .build();

        Session session = Session.builder()
                .id(1)
                .startTime(LocalTime.of(7, 0))
                .endTime(LocalTime.of(8, 0))
                .price(150000)
                .createdAt(new Date())
                .build();

        Transaction transaction = Transaction.builder()
                .id(1)
                .member(member)
                .reservation(null)
                .promo(null)
                .user(user)
                .overallTotal(BigDecimal.valueOf(150000))
                .paymentTotal(BigDecimal.valueOf(150000))
                .paymentMethod("Cash")
                .paymentStatus("Paid")
                .idOnlinePayment("ONL12345")
                .createdAt(new Date())
                .updatedAt(new Date())
                .build();

        TransactionDetail transactionDetail = TransactionDetail.builder()
                .id(1)
                .transaction(transaction)
                .session(session)
                .description("Gym Session")
                .subTotal(BigDecimal.valueOf(150000))
                .createdAt(new Date())
                .build();

        assertEquals(1, transactionDetail.getId());
        assertEquals("Andi Pratama", transactionDetail.getTransaction().getUser().getName());
        assertEquals("Gym Session", transactionDetail.getDescription());
        assertEquals(BigDecimal.valueOf(150000), transactionDetail.getSubTotal());
        assertNotNull(transactionDetail.getCreatedAt());
    }
}
