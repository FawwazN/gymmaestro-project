package com.gymmaestro.api.model.response;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

class MemberResponseTest {

    @Test
    void testMemberResponse() {
        UserResponse user = UserResponse.builder()
                .id("1")
                .name("Budi Santoso")
                .email("budi@example.com")
                .address("Jl. Raya No. 30, Surabaya")
                .birthDate(LocalDate.of(1992, 5, 15))
                .imageUrl("http://example.com/images/budi.jpg")
                .role("Member")
                .build();

        TransactionDetailResponse transactionDetail = TransactionDetailResponse.builder()
                .id(1)
                .id_transaction(1)
                .id_session(1)
                .sub_total(new BigDecimal("150000"))
                .build();

        TransactionResponse transaction = TransactionResponse.builder()
                .id(1)
                .createdAt(new Date())
                .id_member(1)
                .id_reservation(1)
                .id_promo(1)
                .id_cashier("T001")
                .payment_method("Debit Card")
                .overall_total(new BigDecimal("150000"))
                .payment_total(new BigDecimal("150000"))
                .paymentStatus("Completed")
                .transactionDetail(Arrays.asList(transactionDetail))
                .build();

        MemberResponse memberResponse = MemberResponse.builder()
                .id(1)
                .user(user)
                .join_date(new Date())
                .expired_date(new Date())
                .is_active(true)
                .transaction(transaction)
                .build();

        assertEquals(1, memberResponse.getId());
        assertNotNull(memberResponse.getUser());
        assertEquals("Budi Santoso", memberResponse.getUser().getName());
        assertEquals("budi@example.com", memberResponse.getUser().getEmail());
        assertEquals("Jl. Raya No. 30, Surabaya", memberResponse.getUser().getAddress());
        assertEquals(LocalDate.of(1992, 5, 15), memberResponse.getUser().getBirthDate());
        assertEquals("http://example.com/images/budi.jpg", memberResponse.getUser().getImageUrl());
        assertEquals("Member", memberResponse.getUser().getRole());
        assertNotNull(memberResponse.getTransaction());
        assertEquals(new BigDecimal("150000"), memberResponse.getTransaction().getOverall_total());
        assertEquals("Completed", memberResponse.getTransaction().getPaymentStatus());
        assertTrue(memberResponse.getIs_active());
    }

    @Test
    void testBuilder() {
        UserResponse user = UserResponse.builder()
                .id("1")
                .name("Budi Santoso")
                .email("budi@example.com")
                .address("Jl. Raya No. 30, Surabaya")
                .birthDate(LocalDate.of(1992, 5, 15))
                .imageUrl("http://example.com/images/budi.jpg")
                .role("Member")
                .build();

        TransactionDetailResponse transactionDetail = TransactionDetailResponse.builder()
                .id(1)
                .id_transaction(1)
                .id_session(1)
                .sub_total(new BigDecimal("150000"))
                .build();

        TransactionResponse transaction = TransactionResponse.builder()
                .id(1)
                .createdAt(new Date())
                .id_member(1)
                .id_reservation(1)
                .id_promo(1)
                .id_cashier("T001")
                .payment_method("Debit Card")
                .overall_total(new BigDecimal("150000"))
                .payment_total(new BigDecimal("150000"))
                .paymentStatus("Completed")
                .transactionDetail(Arrays.asList(transactionDetail))
                .build();

        MemberResponse memberResponse = MemberResponse.builder()
                .id(1)
                .user(user)
                .join_date(new Date())
                .expired_date(new Date())
                .is_active(true)
                .transaction(transaction)
                .build();

        assertEquals(1, memberResponse.getId());
        assertNotNull(memberResponse.getUser());
        assertEquals("Budi Santoso", memberResponse.getUser().getName());
        assertEquals("budi@example.com", memberResponse.getUser().getEmail());
        assertEquals("Jl. Raya No. 30, Surabaya", memberResponse.getUser().getAddress());
        assertEquals(LocalDate.of(1992, 5, 15), memberResponse.getUser().getBirthDate());
        assertEquals("http://example.com/images/budi.jpg", memberResponse.getUser().getImageUrl());
        assertEquals("Member", memberResponse.getUser().getRole());
        assertNotNull(memberResponse.getTransaction());
        assertEquals(new BigDecimal("150000"), memberResponse.getTransaction().getOverall_total());
        assertEquals("Completed", memberResponse.getTransaction().getPaymentStatus());
        assertTrue(memberResponse.getIs_active());
    }

    @Test
    void testNoArgsConstructor() {
        MemberResponse memberResponse = new MemberResponse();
        assertNull(memberResponse.getId());
        assertNull(memberResponse.getUser());
        assertNull(memberResponse.getJoin_date());
        assertNull(memberResponse.getExpired_date());
        assertNull(memberResponse.getIs_active());
        assertNull(memberResponse.getTransaction());
    }

    @Test
    void testAllArgsConstructor() {
        UserResponse user = new UserResponse("1", "Budi Santoso", "budi@example.com", "Jl. Raya No. 30, Surabaya", LocalDate.of(1992, 5, 15), "http://example.com/images/budi.jpg", "Member");
        TransactionDetailResponse transactionDetail = new TransactionDetailResponse(1, 1, 1, new BigDecimal("150000"));
        TransactionResponse transaction = new TransactionResponse(1, new Date(), 1, 1, 1, "T001", "Debit Card", new BigDecimal("150000"), new BigDecimal("150000"), "Completed", Arrays.asList(transactionDetail));

        MemberResponse memberResponse = new MemberResponse(1, user, new Date(), new Date(), true, transaction);

        assertEquals(1, memberResponse.getId());
        assertNotNull(memberResponse.getUser());
        assertEquals("Budi Santoso", memberResponse.getUser().getName());
        assertEquals("budi@example.com", memberResponse.getUser().getEmail());
        assertEquals("Jl. Raya No. 30, Surabaya", memberResponse.getUser().getAddress());
        assertEquals(LocalDate.of(1992, 5, 15), memberResponse.getUser().getBirthDate());
        assertEquals("http://example.com/images/budi.jpg", memberResponse.getUser().getImageUrl());
        assertEquals("Member", memberResponse.getUser().getRole());
        assertNotNull(memberResponse.getTransaction());
        assertEquals(new BigDecimal("150000"), memberResponse.getTransaction().getOverall_total());
        assertEquals("Completed", memberResponse.getTransaction().getPaymentStatus());
        assertTrue(memberResponse.getIs_active());
    }
}
