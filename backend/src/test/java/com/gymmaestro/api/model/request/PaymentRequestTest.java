package com.gymmaestro.api.model.request;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PaymentRequestTest {

    @Test
    void testPaymentRequest() {
        PaymentRequest paymentRequest = new PaymentRequest();
        paymentRequest.setTransactionId(123);
        paymentRequest.setPaymentType("Transfer");

        assertEquals(123, paymentRequest.getTransactionId());
        assertEquals("Transfer", paymentRequest.getPaymentType());
    }

    @Test
    void testPaymentRequestWithBuilder() {
        PaymentRequest paymentRequest = PaymentRequest.builder()
                .transactionId(456)
                .paymentType("Cash")
                .build();

        assertEquals(456, paymentRequest.getTransactionId());
        assertEquals("Cash", paymentRequest.getPaymentType());
    }

    @Test
    void testBuilder() {
        PaymentRequest paymentRequest = PaymentRequest.builder()
                .transactionId(789)
                .paymentType("Credit Card")
                .build();

        assertEquals(789, paymentRequest.getTransactionId());
        assertEquals("Credit Card", paymentRequest.getPaymentType());
    }
}
