package com.gymmaestro.api.model.response;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

class TransactionResponseTest {

    @Test
    void testTransactionResponse() {
        TransactionDetailResponse detail1 = TransactionDetailResponse.builder()
                .id(1)
                .id_transaction(101)
                .id_session(301)
                .sub_total(new BigDecimal("100000"))
                .build();

        TransactionDetailResponse detail2 = TransactionDetailResponse.builder()
                .id(2)
                .id_transaction(101)
                .id_session(302)
                .sub_total(new BigDecimal("50000"))
                .build();

        TransactionResponse transactionResponse = TransactionResponse.builder()
                .id(101)
                .createdAt(new Date())
                .id_member(1)
                .id_reservation(201)
                .id_promo(301)
                .id_cashier("cashier001")
                .payment_method("credit card")
                .overall_total(new BigDecimal("150000"))
                .payment_total(new BigDecimal("150000"))
                .paymentStatus("paid")
                .transactionDetail(Arrays.asList(detail1, detail2))
                .build();

        assertEquals(101, transactionResponse.getId());
        assertNotNull(transactionResponse.getCreatedAt());
        assertEquals(1, transactionResponse.getId_member());
        assertEquals(201, transactionResponse.getId_reservation());
        assertEquals(301, transactionResponse.getId_promo());
        assertEquals("cashier001", transactionResponse.getId_cashier());
        assertEquals("credit card", transactionResponse.getPayment_method());
        assertEquals(new BigDecimal("150000"), transactionResponse.getOverall_total());
        assertEquals(new BigDecimal("150000"), transactionResponse.getPayment_total());
        assertEquals("paid", transactionResponse.getPaymentStatus());
        assertEquals(2, transactionResponse.getTransactionDetail().size());
        assertEquals(new BigDecimal("100000"), transactionResponse.getTransactionDetail().get(0).getSub_total());
    }

    @Test
    void testAllArgsConstructor() {
        TransactionDetailResponse detail1 = new TransactionDetailResponse(1, 101, 301, new BigDecimal("100000"));
        TransactionDetailResponse detail2 = new TransactionDetailResponse(2, 101, 302, new BigDecimal("50000"));

        TransactionResponse transactionResponse = new TransactionResponse(101, new Date(), 1, 201, 301, "cashier001", "credit card", new BigDecimal("150000"), new BigDecimal("150000"), "paid", Arrays.asList(detail1, detail2));

        assertEquals(101, transactionResponse.getId());
        assertNotNull(transactionResponse.getCreatedAt());
        assertEquals(1, transactionResponse.getId_member());
        assertEquals(201, transactionResponse.getId_reservation());
        assertEquals(301, transactionResponse.getId_promo());
        assertEquals("cashier001", transactionResponse.getId_cashier());
        assertEquals("credit card", transactionResponse.getPayment_method());
        assertEquals(new BigDecimal("150000"), transactionResponse.getOverall_total());
        assertEquals(new BigDecimal("150000"), transactionResponse.getPayment_total());
        assertEquals("paid", transactionResponse.getPaymentStatus());
        assertEquals(2, transactionResponse.getTransactionDetail().size());
        assertEquals(new BigDecimal("100000"), transactionResponse.getTransactionDetail().get(0).getSub_total());
    }
}