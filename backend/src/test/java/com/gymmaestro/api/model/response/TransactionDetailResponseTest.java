package com.gymmaestro.api.model.response;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class TransactionDetailResponseTest {

    @Test
    void testTransactionDetailResponse() {
        TransactionDetailResponse transactionDetailResponse = TransactionDetailResponse.builder()
                .id(1)
                .id_transaction(101)
                .id_session(202)
                .sub_total(new BigDecimal("150000"))
                .build();

        assertEquals(1, transactionDetailResponse.getId());
        assertEquals(101, transactionDetailResponse.getId_transaction());
        assertEquals(202, transactionDetailResponse.getId_session());
        assertEquals(new BigDecimal("150000"), transactionDetailResponse.getSub_total());
    }

    @Test
    void testAllArgsConstructor() {
        TransactionDetailResponse transactionDetailResponse = new TransactionDetailResponse(1, 101, 202, new BigDecimal("150000"));

        assertEquals(1, transactionDetailResponse.getId());
        assertEquals(101, transactionDetailResponse.getId_transaction());
        assertEquals(202, transactionDetailResponse.getId_session());
        assertEquals(new BigDecimal("150000"), transactionDetailResponse.getSub_total());
    }
}