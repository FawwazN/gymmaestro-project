package com.gymmaestro.api.model.response;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CommonResponseTest {

    @Test
    void testCommonResponse() {
        PagingResponse paging = PagingResponse.builder()
                .totalPages(10)
                .totalElement(100L)
                .page(1)
                .size(10)
                .hasNext(true)
                .hasPrevious(false)
                .build();

        CommonResponse<String> commonResponse = CommonResponse.<String>builder()
                .statusCode(200)
                .message("Request successful")
                .data("Data loaded successfully")
                .paging(paging)
                .build();

        assertEquals(200, commonResponse.getStatusCode());
        assertEquals("Request successful", commonResponse.getMessage());
        assertEquals("Data loaded successfully", commonResponse.getData());
        assertNotNull(commonResponse.getPaging());
        assertEquals(10, commonResponse.getPaging().getTotalPages());
        assertEquals(100L, commonResponse.getPaging().getTotalElement());
        assertEquals(1, commonResponse.getPaging().getPage());
        assertEquals(10, commonResponse.getPaging().getSize());
        assertTrue(commonResponse.getPaging().getHasNext());
        assertFalse(commonResponse.getPaging().getHasPrevious());
    }

    @Test
    void testBuilder() {
        PagingResponse paging = PagingResponse.builder()
                .totalPages(10)
                .totalElement(100L)
                .page(1)
                .size(10)
                .hasNext(true)
                .hasPrevious(false)
                .build();

        CommonResponse<String> commonResponse = CommonResponse.<String>builder()
                .statusCode(200)
                .message("Request successful")
                .data("Data loaded successfully")
                .paging(paging)
                .build();

        assertEquals(200, commonResponse.getStatusCode());
        assertEquals("Request successful", commonResponse.getMessage());
        assertEquals("Data loaded successfully", commonResponse.getData());
        assertNotNull(commonResponse.getPaging());
        assertEquals(10, commonResponse.getPaging().getTotalPages());
        assertEquals(100L, commonResponse.getPaging().getTotalElement());
        assertEquals(1, commonResponse.getPaging().getPage());
        assertEquals(10, commonResponse.getPaging().getSize());
        assertTrue(commonResponse.getPaging().getHasNext());
        assertFalse(commonResponse.getPaging().getHasPrevious());
    }

    @Test
    void testNoArgsConstructor() {
        CommonResponse<String> commonResponse = new CommonResponse<>();
        assertNull(commonResponse.getStatusCode());
        assertNull(commonResponse.getMessage());
        assertNull(commonResponse.getData());
        assertNull(commonResponse.getPaging());
    }

    @Test
    void testAllArgsConstructor() {
        PagingResponse paging = new PagingResponse(10, 100L, 1, 10, true, false);
        CommonResponse<String> commonResponse = new CommonResponse<>(200, "Request successful", "Data loaded successfully", paging);

        assertEquals(200, commonResponse.getStatusCode());
        assertEquals("Request successful", commonResponse.getMessage());
        assertEquals("Data loaded successfully", commonResponse.getData());
        assertNotNull(commonResponse.getPaging());
        assertEquals(10, commonResponse.getPaging().getTotalPages());
        assertEquals(100L, commonResponse.getPaging().getTotalElement());
        assertEquals(1, commonResponse.getPaging().getPage());
        assertEquals(10, commonResponse.getPaging().getSize());
        assertTrue(commonResponse.getPaging().getHasNext());
        assertFalse(commonResponse.getPaging().getHasPrevious());
    }
}
