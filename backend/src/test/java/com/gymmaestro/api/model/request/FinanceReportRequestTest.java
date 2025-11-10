package com.gymmaestro.api.model.request;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

class FinanceReportRequestTest {

    @Test
    void testFinanceReportRequest() {
        FinanceReportRequest financeReportRequest = FinanceReportRequest.builder()
                .transactionId("TRX12345")
                .memberName("Budi Santoso")
                .transactionType("Pembayaran Membership")
                .originalAmount(new BigDecimal("1000000"))
                .discountAmount(new BigDecimal("150000"))
                .finalAmount(new BigDecimal("850000"))
                .paymentMethod("Transfer Bank")
                .date(new Date())
                .build();

        assertEquals("TRX12345", financeReportRequest.getTransactionId());
        assertEquals("Budi Santoso", financeReportRequest.getMemberName());
        assertEquals("Pembayaran Membership", financeReportRequest.getTransactionType());
        assertEquals(new BigDecimal("1000000"), financeReportRequest.getOriginalAmount());
        assertEquals(new BigDecimal("150000"), financeReportRequest.getDiscountAmount());
        assertEquals(new BigDecimal("850000"), financeReportRequest.getFinalAmount());
        assertEquals("Transfer Bank", financeReportRequest.getPaymentMethod());
        assertNotNull(financeReportRequest.getDate());
    }

    @Test
    void testBuilder() {
        FinanceReportRequest financeReportRequest = FinanceReportRequest.builder()
                .transactionId("TRX12345")
                .memberName("Budi Santoso")
                .transactionType("Pembayaran Membership")
                .originalAmount(new BigDecimal("1000000"))
                .discountAmount(new BigDecimal("150000"))
                .finalAmount(new BigDecimal("850000"))
                .paymentMethod("Transfer Bank")
                .date(new Date())
                .build();

        assertEquals("TRX12345", financeReportRequest.getTransactionId());
        assertEquals("Budi Santoso", financeReportRequest.getMemberName());
        assertEquals("Pembayaran Membership", financeReportRequest.getTransactionType());
        assertEquals(new BigDecimal("1000000"), financeReportRequest.getOriginalAmount());
        assertEquals(new BigDecimal("150000"), financeReportRequest.getDiscountAmount());
        assertEquals(new BigDecimal("850000"), financeReportRequest.getFinalAmount());
        assertEquals("Transfer Bank", financeReportRequest.getPaymentMethod());
        assertNotNull(financeReportRequest.getDate());
    }
}
