package com.gymmaestro.api.model.request;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class CreateMemberRequestTest {

    @Test
    void testCreateMemberRequest() {
        CreateMemberRequest createMemberRequest = CreateMemberRequest.builder()
                .id_user("user456")
                .id_promo(1)
                .overall_total(BigDecimal.valueOf(200000))
                .payment_total(BigDecimal.valueOf(180000))
                .id_online_payment("online123")
                .build();

        assertEquals("user456", createMemberRequest.getId_user());
        assertEquals(1, createMemberRequest.getId_promo());
        assertEquals(BigDecimal.valueOf(200000), createMemberRequest.getOverall_total());
        assertEquals(BigDecimal.valueOf(180000), createMemberRequest.getPayment_total());
        assertEquals("online123", createMemberRequest.getId_online_payment());
    }

    @Test
    void testBuilder() {
        CreateMemberRequest createMemberRequest = CreateMemberRequest.builder()
                .id_user("user456")
                .id_promo(1)
                .overall_total(BigDecimal.valueOf(200000))
                .payment_total(BigDecimal.valueOf(180000))
                .id_online_payment("online123")
                .build();

        assertEquals("user456", createMemberRequest.getId_user());
        assertEquals(1, createMemberRequest.getId_promo());
        assertEquals(BigDecimal.valueOf(200000), createMemberRequest.getOverall_total());
        assertEquals(BigDecimal.valueOf(180000), createMemberRequest.getPayment_total());
        assertEquals("online123", createMemberRequest.getId_online_payment());
    }
}
