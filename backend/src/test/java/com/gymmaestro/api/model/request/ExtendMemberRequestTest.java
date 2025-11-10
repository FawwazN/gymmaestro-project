package com.gymmaestro.api.model.request;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class ExtendMemberRequestTest {

    @Test
    void testExtendMemberRequest() {
        ExtendMemberRequest extendMemberRequest = ExtendMemberRequest.builder()
                .id_member(123)
                .id_promo(456)
                .overall_total(new BigDecimal("500000"))
                .payment_total(new BigDecimal("450000"))
                .id_online_payment("INV12345")
                .build();

        assertEquals(123, extendMemberRequest.getId_member());
        assertEquals(456, extendMemberRequest.getId_promo());
        assertEquals(new BigDecimal("500000"), extendMemberRequest.getOverall_total());
        assertEquals(new BigDecimal("450000"), extendMemberRequest.getPayment_total());
        assertEquals("INV12345", extendMemberRequest.getId_online_payment());
    }

    @Test
    void testBuilder() {
        ExtendMemberRequest extendMemberRequest = ExtendMemberRequest.builder()
                .id_member(123)
                .id_promo(456)
                .overall_total(new BigDecimal("500000"))
                .payment_total(new BigDecimal("450000"))
                .id_online_payment("INV12345")
                .build();

        assertEquals(123, extendMemberRequest.getId_member());
        assertEquals(456, extendMemberRequest.getId_promo());
        assertEquals(new BigDecimal("500000"), extendMemberRequest.getOverall_total());
        assertEquals(new BigDecimal("450000"), extendMemberRequest.getPayment_total());
        assertEquals("INV12345", extendMemberRequest.getId_online_payment());
    }
}
