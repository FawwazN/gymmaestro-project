package com.gymmaestro.api.model.request;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

class PromoCreateRequestTest {

    @Test
    void testPromoCreateRequest() throws Exception {
        PromoCreateRequest promoCreateRequest = PromoCreateRequest.builder()
                .promoCode("PROMO2025")
                .name("Diskon Akhir Tahun")
                .description("Diskon besar untuk akhir tahun")
                .discount(new BigDecimal("150000"))
                .expiredDate(new SimpleDateFormat("dd-MM-yyyy").parse("31-12-2025"))
                .build();

        assertEquals("PROMO2025", promoCreateRequest.getPromoCode());
        assertEquals("Diskon Akhir Tahun", promoCreateRequest.getName());
        assertEquals("Diskon besar untuk akhir tahun", promoCreateRequest.getDescription());
        assertEquals(new BigDecimal("150000"), promoCreateRequest.getDiscount());
        assertEquals(new SimpleDateFormat("dd-MM-yyyy").parse("31-12-2025"), promoCreateRequest.getExpiredDate());
    }

    @Test
    void testBuilder() {
        PromoCreateRequest promoCreateRequest = PromoCreateRequest.builder()
                .promoCode("PROMO2026")
                .name("Diskon Musim Panas")
                .description("Diskon besar untuk musim panas")
                .discount(new BigDecimal("200000"))
                .expiredDate(new Date())
                .build();

        assertEquals("PROMO2026", promoCreateRequest.getPromoCode());
        assertEquals("Diskon Musim Panas", promoCreateRequest.getName());
        assertEquals("Diskon besar untuk musim panas", promoCreateRequest.getDescription());
        assertEquals(new BigDecimal("200000"), promoCreateRequest.getDiscount());
        assertNotNull(promoCreateRequest.getExpiredDate());
    }
}
