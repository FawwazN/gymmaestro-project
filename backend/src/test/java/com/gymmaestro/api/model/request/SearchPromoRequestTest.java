package com.gymmaestro.api.model.request;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SearchPromoRequestTest {

    @Test
    void testSearchPromoRequest() {
        SearchPromoRequest request = SearchPromoRequest.builder()
                .page(1)
                .size(10)
                .sortBy("promoCode")
                .direction("asc")
                .promoCode("MERDEKA75")
                .build();

        assertEquals(1, request.getPage());
        assertEquals(10, request.getSize());
        assertEquals("promoCode", request.getSortBy());
        assertEquals("asc", request.getDirection());
        assertEquals("MERDEKA75", request.getPromoCode());
    }

    @Test
    void testBuilder() {
        SearchPromoRequest request = SearchPromoRequest.builder()
                .page(2)
                .size(15)
                .sortBy("promoCode")
                .direction("desc")
                .promoCode("NEWYEAR100")
                .build();

        assertEquals(2, request.getPage());
        assertEquals(15, request.getSize());
        assertEquals("promoCode", request.getSortBy());
        assertEquals("desc", request.getDirection());
        assertEquals("NEWYEAR100", request.getPromoCode());
    }
}
