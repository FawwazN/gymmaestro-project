package com.gymmaestro.api.model.response;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AuthResponseTest {

    @Test
    void testAuthResponse() {
        String token = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJleHBpcmVkIjoidGVzdCIsImZyb20iOiJ1c2VyIiwiaWF0IjoxNjg1NjQ3MTYyfQ.7LQ5JlZcdXYoD2h4Vg9EzETQ7h09s2pEwzKAsMeRHsA";
        String refreshToken = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJleHBpcmVkIjoidGVzdCIsImZyb20iOiJ1c2VyIiwiaWF0IjoxNjg1NjQ3MTYyfQ.7LQ5JlZcdXYoD2h4Vg9EzETQ7h09s2pEwzKAsMeRHsA";
        String id = "12345";
        String name = "Budi Santoso";
        String email = "budi.santoso@email.com";
        String role = "admin";

        AuthResponse authResponse = new AuthResponse(token, refreshToken, id, name, email, role);

        assertEquals(token, authResponse.getToken());
        assertEquals(refreshToken, authResponse.getRefreshToken());
        assertEquals(id, authResponse.getId());
        assertEquals(name, authResponse.getName());
        assertEquals(email, authResponse.getEmail());
        assertEquals(role, authResponse.getRole());
    }

    @Test
    void testBuilder() {
        String token = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJleHBpcmVkIjoidGVzdCIsImZyb20iOiJ1c2VyIiwiaWF0IjoxNjg1NjQ3MTYyfQ.7LQ5JlZcdXYoD2h4Vg9EzETQ7h09s2pEwzKAsMeRHsA";
        String refreshToken = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJleHBpcmVkIjoidGVzdCIsImZyb20iOiJ1c2VyIiwiaWF0IjoxNjg1NjQ3MTYyfQ.7LQ5JlZcdXYoD2h4Vg9EzETQ7h09s2pEwzKAsMeRHsA";
        String id = "12345";
        String name = "Budi Santoso";
        String email = "budi.santoso@email.com";
        String role = "admin";

        AuthResponse authResponse = AuthResponse.builder()
                .token(token)
                .refreshToken(refreshToken)
                .id(id)
                .name(name)
                .email(email)
                .role(role)
                .build();

        assertEquals(token, authResponse.getToken());
        assertEquals(refreshToken, authResponse.getRefreshToken());
        assertEquals(id, authResponse.getId());
        assertEquals(name, authResponse.getName());
        assertEquals(email, authResponse.getEmail());
        assertEquals(role, authResponse.getRole());
    }

    @Test
    void testNoArgsConstructor() {
        AuthResponse authResponse = new AuthResponse();
        assertNull(authResponse.getToken());
        assertNull(authResponse.getRefreshToken());
        assertNull(authResponse.getId());
        assertNull(authResponse.getName());
        assertNull(authResponse.getEmail());
        assertNull(authResponse.getRole());
    }

    @Test
    void testAllArgsConstructor() {
        String token = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJleHBpcmVkIjoidGVzdCIsImZyb20iOiJ1c2VyIiwiaWF0IjoxNjg1NjQ3MTYyfQ.7LQ5JlZcdXYoD2h4Vg9EzETQ7h09s2pEwzKAsMeRHsA";
        String refreshToken = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJleHBpcmVkIjoidGVzdCIsImZyb20iOiJ1c2VyIiwiaWF0IjoxNjg1NjQ3MTYyfQ.7LQ5JlZcdXYoD2h4Vg9EzETQ7h09s2pEwzKAsMeRHsA";
        String id = "12345";
        String name = "Budi Santoso";
        String email = "budi.santoso@email.com";
        String role = "admin";

        AuthResponse authResponse = new AuthResponse(token, refreshToken, id, name, email, role);

        assertEquals(token, authResponse.getToken());
        assertEquals(refreshToken, authResponse.getRefreshToken());
        assertEquals(id, authResponse.getId());
        assertEquals(name, authResponse.getName());
        assertEquals(email, authResponse.getEmail());
        assertEquals(role, authResponse.getRole());
    }
}
