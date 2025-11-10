package com.gymmaestro.api.model.response;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PagingResponseTest {

    @Test
    void testPagingResponse() {
        PagingResponse pagingResponse = PagingResponse.builder()
                .totalPages(5)
                .totalElement(100L)
                .page(1)
                .size(20)
                .hasNext(true)
                .hasPrevious(false)
                .build();

        assertEquals(5, pagingResponse.getTotalPages());
        assertEquals(100L, pagingResponse.getTotalElement());
        assertEquals(1, pagingResponse.getPage());
        assertEquals(20, pagingResponse.getSize());
        assertTrue(pagingResponse.getHasNext());
        assertFalse(pagingResponse.getHasPrevious());
    }

    @Test
    void testBuilder() {
        PagingResponse pagingResponse = PagingResponse.builder()
                .totalPages(10)
                .totalElement(200L)
                .page(2)
                .size(50)
                .hasNext(true)
                .hasPrevious(true)
                .build();

        assertEquals(10, pagingResponse.getTotalPages());
        assertEquals(200L, pagingResponse.getTotalElement());
        assertEquals(2, pagingResponse.getPage());
        assertEquals(50, pagingResponse.getSize());
        assertTrue(pagingResponse.getHasNext());
        assertTrue(pagingResponse.getHasPrevious());
    }

    @Test
    void testNoArgsConstructor() {
        PagingResponse pagingResponse = new PagingResponse();
        assertNull(pagingResponse.getTotalPages());
        assertNull(pagingResponse.getTotalElement());
        assertNull(pagingResponse.getPage());
        assertNull(pagingResponse.getSize());
        assertNull(pagingResponse.getHasNext());
        assertNull(pagingResponse.getHasPrevious());
    }

    @Test
    void testAllArgsConstructor() {
        PagingResponse pagingResponse = new PagingResponse(10, 200L, 2, 50, true, true);

        assertEquals(10, pagingResponse.getTotalPages());
        assertEquals(200L, pagingResponse.getTotalElement());
        assertEquals(2, pagingResponse.getPage());
        assertEquals(50, pagingResponse.getSize());
        assertTrue(pagingResponse.getHasNext());
        assertTrue(pagingResponse.getHasPrevious());
    }
}
