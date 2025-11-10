package com.gymmaestro.api.model.request;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AuthRequestTest {

    @Test
    void testAuthRequest() {
        AuthRequest authRequest = new AuthRequest();
        authRequest.setEmail("budi.santoso@example.com");
        authRequest.setPassword("password123");

        assertEquals("budi.santoso@example.com", authRequest.getEmail());
        assertEquals("password123", authRequest.getPassword());
    }
}
