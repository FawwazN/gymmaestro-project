package com.gymmaestro.api.model.request;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class CreateTrainerRequestTest {

    @Test
    void testCreateTrainerRequest() {
        MockMultipartFile image = new MockMultipartFile("imageUrl", "trainer.jpg", "image/jpeg", new byte[0]);

        CreateTrainerRequest createTrainerRequest = CreateTrainerRequest.builder()
                .name("Andi Pratama")
                .email("andi@gmail.com")
                .password("password123")
                .confirmPassword("password123")
                .birthDate(LocalDate.of(1990, 5, 15))
                .address("Jl. Merdeka No. 1, Yogyakarta")
                .imageUrl(image)
                .bio("Pelatih berpengalaman dalam fitness dan olahraga")
                .capacity(20)
                .build();

        assertEquals("Andi Pratama", createTrainerRequest.getName());
        assertEquals("andi@gmail.com", createTrainerRequest.getEmail());
        assertEquals("password123", createTrainerRequest.getPassword());
        assertEquals("password123", createTrainerRequest.getConfirmPassword());
        assertEquals(LocalDate.of(1990, 5, 15), createTrainerRequest.getBirthDate());
        assertEquals("Jl. Merdeka No. 1, Yogyakarta", createTrainerRequest.getAddress());
        assertNotNull(createTrainerRequest.getImageUrl());
        assertEquals("Pelatih berpengalaman dalam fitness dan olahraga", createTrainerRequest.getBio());
        assertEquals(20, createTrainerRequest.getCapacity());
    }

    @Test
    void testBuilder() {
        MockMultipartFile image = new MockMultipartFile("imageUrl", "trainer.jpg", "image/jpeg", new byte[0]);

        CreateTrainerRequest createTrainerRequest = CreateTrainerRequest.builder()
                .name("Andi Pratama")
                .email("andi@gmail.com")
                .password("password123")
                .confirmPassword("password123")
                .birthDate(LocalDate.of(1990, 5, 15))
                .address("Jl. Merdeka No. 1, Yogyakarta")
                .imageUrl(image)
                .bio("Pelatih berpengalaman dalam fitness dan olahraga")
                .capacity(20)
                .build();

        assertEquals("Andi Pratama", createTrainerRequest.getName());
        assertEquals("andi@gmail.com", createTrainerRequest.getEmail());
        assertEquals("password123", createTrainerRequest.getPassword());
        assertEquals("password123", createTrainerRequest.getConfirmPassword());
        assertEquals(LocalDate.of(1990, 5, 15), createTrainerRequest.getBirthDate());
        assertEquals("Jl. Merdeka No. 1, Yogyakarta", createTrainerRequest.getAddress());
        assertNotNull(createTrainerRequest.getImageUrl());
        assertEquals("Pelatih berpengalaman dalam fitness dan olahraga", createTrainerRequest.getBio());
        assertEquals(20, createTrainerRequest.getCapacity());
    }
}
