package com.gymmaestro.api.model.response;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class UserResponseTest {

    @Test
    void testUserResponse() {
        UserResponse userResponse = UserResponse.builder()
                .id("user123")
                .name("Andi Saputra")
                .email("andi.saputra@gmail.com")
                .address("Jl. Merdeka No. 45, Yogyakarta")
                .birthDate(LocalDate.of(1990, 5, 12))
                .imageUrl("http://example.com/images/andi.jpg")
                .role("Member")
                .build();

        assertEquals("user123", userResponse.getId());
        assertEquals("Andi Saputra", userResponse.getName());
        assertEquals("andi.saputra@gmail.com", userResponse.getEmail());
        assertEquals("Jl. Merdeka No. 45, Yogyakarta", userResponse.getAddress());
        assertEquals(LocalDate.of(1990, 5, 12), userResponse.getBirthDate());
        assertEquals("http://example.com/images/andi.jpg", userResponse.getImageUrl());
        assertEquals("Member", userResponse.getRole());
    }

    @Test
    void testAllArgsConstructor() {
        UserResponse userResponse = new UserResponse("user123", "Andi Saputra", "andi.saputra@gmail.com", "Jl. Merdeka No. 45, Yogyakarta", LocalDate.of(1990, 5, 12), "http://example.com/images/andi.jpg", "Member");

        assertEquals("user123", userResponse.getId());
        assertEquals("Andi Saputra", userResponse.getName());
        assertEquals("andi.saputra@gmail.com", userResponse.getEmail());
        assertEquals("Jl. Merdeka No. 45, Yogyakarta", userResponse.getAddress());
        assertEquals(LocalDate.of(1990, 5, 12), userResponse.getBirthDate());
        assertEquals("http://example.com/images/andi.jpg", userResponse.getImageUrl());
        assertEquals("Member", userResponse.getRole());
    }
}