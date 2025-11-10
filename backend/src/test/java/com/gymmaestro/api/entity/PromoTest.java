package com.gymmaestro.api.entity;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

class PromoTest {

    @Test
    void testPromoBuilder() throws Exception {
        SimpleDateFormat sdfTanggal = new SimpleDateFormat("dd-MM-yyyy");
        SimpleDateFormat sdfWaktu = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

        Date expiredDate = sdfTanggal.parse("17-08-2025");
        Date createdAt = sdfWaktu.parse("2025-04-26 10:45:00");

        Promo promo = Promo.builder()
                .id(1)
                .promoCode("MERDEKA45")
                .name("Promo Kemerdekaan")
                .description("Diskon spesial HUT RI ke-80")
                .discount(new BigDecimal("45000.00"))
                .expiredDate(expiredDate)
                .createdAt(createdAt)
                .build();

        assertEquals(1, promo.getId());
        assertEquals("MERDEKA45", promo.getPromoCode());
        assertEquals("Promo Kemerdekaan", promo.getName());
        assertEquals("Diskon spesial HUT RI ke-80", promo.getDescription());
        assertEquals(new BigDecimal("45000.00"), promo.getDiscount());
        assertEquals(expiredDate, promo.getExpiredDate());
        assertEquals(createdAt, promo.getCreatedAt());
    }
}
