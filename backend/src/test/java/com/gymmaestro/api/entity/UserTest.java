package com.gymmaestro.api.entity;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class UserTest {

    @Test
    void testUserBuilder() {
        Role role = Role.builder()
                .id(1)
                .role("Admin")
                .build();

        User user = User.builder()
                .id("uuid123")
                .role(role)
                .name("Budi Santoso")
                .email("budi.santoso@example.com")
                .password("password123")
                .birthDate(LocalDate.of(1995, 8, 20))
                .address("Jl. Merdeka No. 10, Jakarta")
                .imageUrl("http://example.com/budi.jpg")
                .build();

        assertEquals("uuid123", user.getId());
        assertEquals("Admin", user.getRole().getRole());
        assertEquals("Budi Santoso", user.getName());
        assertEquals("budi.santoso@example.com", user.getEmail());
        assertEquals("password123", user.getPassword());
        assertEquals(LocalDate.of(1995, 8, 20), user.getBirthDate());
        assertEquals("Jl. Merdeka No. 10, Jakarta", user.getAddress());
        assertEquals("http://example.com/budi.jpg", user.getImageUrl());
    }
}
