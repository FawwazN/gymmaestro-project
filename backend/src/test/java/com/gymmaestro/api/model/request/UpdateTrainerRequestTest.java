package com.gymmaestro.api.model.request;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class UpdateTrainerRequestTest {

    @Test
    void testUpdateTrainerRequest() {
        Integer id = 1;
        String name = "Budi Santoso";
        String email = "budi.santoso@mail.com";
        LocalDate birthDate = LocalDate.of(1990, 5, 20);
        String address = "Jl. Merdeka No. 10, Jakarta";
        MockMultipartFile imageUrl = new MockMultipartFile("image", "trainer.jpg", "image/jpeg", new byte[0]);
        String bio = "Pelatih berpengalaman dalam olahraga fitness dan kebugaran.";
        Integer capacity = 20;

        UpdateTrainerRequest request = UpdateTrainerRequest.builder()
                .id(id)
                .name(name)
                .email(email)
                .birthDate(birthDate)
                .address(address)
                .imageUrl(imageUrl)
                .bio(bio)
                .capacity(capacity)
                .build();

        assertEquals(id, request.getId());
        assertEquals(name, request.getName());
        assertEquals(email, request.getEmail());
        assertEquals(birthDate, request.getBirthDate());
        assertEquals(address, request.getAddress());
        assertEquals(imageUrl, request.getImageUrl());
        assertEquals(bio, request.getBio());
        assertEquals(capacity, request.getCapacity());
    }

    @Test
    void testBuilder() {
        Integer id = 2;
        String name = "Agus Santoso";
        String email = "agus.santoso@mail.com";
        LocalDate birthDate = LocalDate.of(1988, 7, 15);
        String address = "Jl. Merdeka No. 12, Jakarta";
        MockMultipartFile imageUrl = new MockMultipartFile("image", "trainer2.jpg", "image/jpeg", new byte[0]);
        String bio = "Pelatih yang berfokus pada pengembangan fisik dan mental.";
        Integer capacity = 30;

        UpdateTrainerRequest request = UpdateTrainerRequest.builder()
                .id(id)
                .name(name)
                .email(email)
                .birthDate(birthDate)
                .address(address)
                .imageUrl(imageUrl)
                .bio(bio)
                .capacity(capacity)
                .build();

        assertEquals(id, request.getId());
        assertEquals(name, request.getName());
        assertEquals(email, request.getEmail());
        assertEquals(birthDate, request.getBirthDate());
        assertEquals(address, request.getAddress());
        assertEquals(imageUrl, request.getImageUrl());
        assertEquals(bio, request.getBio());
        assertEquals(capacity, request.getCapacity());
    }

    @Test
    void testNoArgsConstructor() {
        UpdateTrainerRequest request = new UpdateTrainerRequest();
        assertNull(request.getId());
        assertNull(request.getName());
        assertNull(request.getEmail());
        assertNull(request.getBirthDate());
        assertNull(request.getAddress());
        assertNull(request.getImageUrl());
        assertNull(request.getBio());
        assertNull(request.getCapacity());
    }

    @Test
    void testAllArgsConstructor() {
        Integer id = 3;
        String name = "Cahyo Prasetyo";
        String email = "cahyo.prasetyo@mail.com";
        LocalDate birthDate = LocalDate.of(1985, 2, 25);
        String address = "Jl. Sudirman No. 8, Jakarta";
        MockMultipartFile imageUrl = new MockMultipartFile("image", "trainer3.jpg", "image/jpeg", new byte[0]);
        String bio = "Pelatih fitness dengan pengalaman lebih dari 10 tahun.";
        Integer capacity = 40;

        UpdateTrainerRequest request = new UpdateTrainerRequest(id, name, email, birthDate, address, imageUrl, bio, capacity);

        assertEquals(id, request.getId());
        assertEquals(name, request.getName());
        assertEquals(email, request.getEmail());
        assertEquals(birthDate, request.getBirthDate());
        assertEquals(address, request.getAddress());
        assertEquals(imageUrl, request.getImageUrl());
        assertEquals(bio, request.getBio());
        assertEquals(capacity, request.getCapacity());
    }
}
