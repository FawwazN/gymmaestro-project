package com.gymmaestro.api.model.request;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PagingAndSortingRequestTest {

    @Test
    void testPagingAndSortingRequest() {
        PagingAndSortingRequest request = PagingAndSortingRequest.builder()
                .page(2)
                .size(10)
                .sortBy("name")
                .build();

        assertEquals(1, request.getPage());
        assertEquals(10, request.getSize());
        assertEquals("name", request.getSortBy());
    }

    @Test
    void testGetPageWhenPageIsLessThanOrEqualToZero() {
        PagingAndSortingRequest request = PagingAndSortingRequest.builder()
                .page(0)
                .size(10)
                .sortBy("name")
                .build();

        assertEquals(0, request.getPage());
    }

    @Test
    void testBuilder() {
        PagingAndSortingRequest request = PagingAndSortingRequest.builder()
                .page(3)
                .size(20)
                .sortBy("date")
                .build();

        assertEquals(2, request.getPage());
        assertEquals(20, request.getSize());
        assertEquals("date", request.getSortBy());
    }
}
