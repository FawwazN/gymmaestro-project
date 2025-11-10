package com.gymmaestro.api.model.response;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

class TrainerResponseTest {

    @Test
    void testTrainerResponse() {
        UserResponse userResponse = UserResponse.builder()
                .id("U123")
                .name("Andi Wijaya")
                .email("andi.wijaya@example.com")
                .address("Jl. Merdeka No. 5, Yogyakarta")
                .birthDate(LocalDate.of(1990, 5, 15))
                .imageUrl("http://example.com/andi.jpg")
                .role("Trainer")
                .build();

        TrainerResponse trainerResponse = TrainerResponse.builder()
                .id(1)
                .user(userResponse)
                .bio("Experienced fitness trainer with a focus on strength training.")
                .capacity(20)
                .createdAt(new Date())
                .build();

        assertEquals(1, trainerResponse.getId());
        assertEquals("Andi Wijaya", trainerResponse.getUser().getName());
        assertEquals("andi.wijaya@example.com", trainerResponse.getUser().getEmail());
        assertEquals("Jl. Merdeka No. 5, Yogyakarta", trainerResponse.getUser().getAddress());
        assertEquals(LocalDate.of(1990, 5, 15), trainerResponse.getUser().getBirthDate());
        assertEquals("Trainer", trainerResponse.getUser().getRole());
        assertEquals("Experienced fitness trainer with a focus on strength training.", trainerResponse.getBio());
        assertEquals(20, trainerResponse.getCapacity());
    }

    @Test
    void testAllArgsConstructor() {
        UserResponse userResponse = new UserResponse("U123", "Andi Wijaya", "andi.wijaya@example.com", "Jl. Merdeka No. 5, Yogyakarta", LocalDate.of(1990, 5, 15), "http://example.com/andi.jpg", "Trainer");

        TrainerResponse trainerResponse = new TrainerResponse(1, userResponse, "Experienced fitness trainer with a focus on strength training.", 20, new Date());

        assertEquals(1, trainerResponse.getId());
        assertEquals("Andi Wijaya", trainerResponse.getUser().getName());
        assertEquals("andi.wijaya@example.com", trainerResponse.getUser().getEmail());
        assertEquals("Jl. Merdeka No. 5, Yogyakarta", trainerResponse.getUser().getAddress());
        assertEquals(LocalDate.of(1990, 5, 15), trainerResponse.getUser().getBirthDate());
        assertEquals("Trainer", trainerResponse.getUser().getRole());
        assertEquals("Experienced fitness trainer with a focus on strength training.", trainerResponse.getBio());
        assertEquals(20, trainerResponse.getCapacity());
    }
}