package com.gymmaestro.api.model.request;

import org.junit.jupiter.api.Test;

import java.util.Calendar;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

class SearchTransactionRequestTest {

    @Test
    void testSearchTransactionRequest() {
        Calendar calendar = Calendar.getInstance();
        calendar.set(2024, Calendar.JANUARY, 5);
        Date tanggalTransaksi = calendar.getTime();

        SearchTransactionRequest request = SearchTransactionRequest.builder()
                .page(1)
                .size(15)
                .sortBy("date")
                .direction("desc")
                .transactionType("Pembayaran Membership")
                .date(tanggalTransaksi)
                .build();

        assertEquals(1, request.getPage());
        assertEquals(15, request.getSize());
        assertEquals("date", request.getSortBy());
        assertEquals("desc", request.getDirection());
        assertEquals("Pembayaran Membership", request.getTransactionType());
        assertEquals(tanggalTransaksi, request.getDate());
    }

    @Test
    void testBuilder() {
        Calendar calendar = Calendar.getInstance();
        calendar.set(2023, Calendar.DECEMBER, 15);
        Date tanggalTransaksi = calendar.getTime();

        SearchTransactionRequest request = SearchTransactionRequest.builder()
                .page(2)
                .size(20)
                .sortBy("transactionType")
                .direction("asc")
                .transactionType("Refund")
                .date(tanggalTransaksi)
                .build();

        assertEquals(2, request.getPage());
        assertEquals(20, request.getSize());
        assertEquals("transactionType", request.getSortBy());
        assertEquals("asc", request.getDirection());
        assertEquals("Refund", request.getTransactionType());
        assertEquals(tanggalTransaksi, request.getDate());
    }
}
