package com.gymmaestro.api.model.response;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ApiResponseTest {

    @Test
    void testApiResponse() {
        boolean success = true;
        String message = "Berhasil mendapatkan data";
        String data = "Data sukses";

        ApiResponse<String> response = ApiResponse.<String>builder()
                .success(success)
                .message(message)
                .data(data)
                .build();

        assertTrue(response.isSuccess());
        assertEquals(message, response.getMessage());
        assertEquals(data, response.getData());
    }

    @Test
    void testBuilder() {
        boolean success = false;
        String message = "Gagal mendapatkan data";
        String data = "Data gagal";

        ApiResponse<String> response = ApiResponse.<String>builder()
                .success(success)
                .message(message)
                .data(data)
                .build();

        assertFalse(response.isSuccess());
        assertEquals(message, response.getMessage());
        assertEquals(data, response.getData());
    }

    @Test
    void testNoArgsConstructor() {
        ApiResponse<String> response = new ApiResponse<>();
        assertFalse(response.isSuccess());
        assertNull(response.getMessage());
        assertNull(response.getData());
    }

    @Test
    void testAllArgsConstructor() {
        boolean success = true;
        String message = "Data ditemukan";
        String data = "Data lengkap";

        ApiResponse<String> response = new ApiResponse<>(success, message, data);

        assertTrue(response.isSuccess());
        assertEquals(message, response.getMessage());
        assertEquals(data, response.getData());
    }
}
