package com.gymmaestro.api.model.response;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

class PromoResponseTest {

    @Test
    void testPromoResponse() {
        Date expiredDate = new Date();

        PromoResponse promoResponse = PromoResponse.builder()
                .id(1)
                .promoCode("DISKON50")
                .name("Promo Diskon 50%")
                .description("Diskon 50% untuk semua member")
                .discount(new BigDecimal("50.00"))
                .expiredDate(expiredDate)
                .build();

        assertEquals(1, promoResponse.getId());
        assertEquals("DISKON50", promoResponse.getPromoCode());
        assertEquals("Promo Diskon 50%", promoResponse.getName());
        assertEquals("Diskon 50% untuk semua member", promoResponse.getDescription());
        assertEquals(new BigDecimal("50.00"), promoResponse.getDiscount());
        assertEquals(expiredDate, promoResponse.getExpiredDate());
    }

    @Test
    void testBuilder() {
        Date expiredDate = new Date();

        PromoResponse promoResponse = PromoResponse.builder()
                .id(2)
                .promoCode("DISKON30")
                .name("Promo Diskon 30%")
                .description("Diskon 30% untuk pembelian pertama")
                .discount(new BigDecimal("30.00"))
                .expiredDate(expiredDate)
                .build();

        assertEquals(2, promoResponse.getId());
        assertEquals("DISKON30", promoResponse.getPromoCode());
        assertEquals("Promo Diskon 30%", promoResponse.getName());
        assertEquals("Diskon 30% untuk pembelian pertama", promoResponse.getDescription());
        assertEquals(new BigDecimal("30.00"), promoResponse.getDiscount());
        assertEquals(expiredDate, promoResponse.getExpiredDate());
    }

    @Test
    void testNoArgsConstructor() {
        PromoResponse promoResponse = new PromoResponse();
        assertNull(promoResponse.getId());
        assertNull(promoResponse.getPromoCode());
        assertNull(promoResponse.getName());
        assertNull(promoResponse.getDescription());
        assertNull(promoResponse.getDiscount());
        assertNull(promoResponse.getExpiredDate());
    }

    @Test
    void testAllArgsConstructor() {
        Date expiredDate = new Date();
        PromoResponse promoResponse = new PromoResponse(3, "DISKON10", "Promo Diskon 10%", "Diskon 10% untuk member lama", new BigDecimal("10.00"), expiredDate);

        assertEquals(3, promoResponse.getId());
        assertEquals("DISKON10", promoResponse.getPromoCode());
        assertEquals("Promo Diskon 10%", promoResponse.getName());
        assertEquals("Diskon 10% untuk member lama", promoResponse.getDescription());
        assertEquals(new BigDecimal("10.00"), promoResponse.getDiscount());
        assertEquals(expiredDate, promoResponse.getExpiredDate());
    }
}
