package com.gymmaestro.api.model.request;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class UserRequestTest {

    @Test
    void testUserRequest() {
        String id = "12345";
        String name = "Andi Wijaya";
        String email = "andi.wijaya@mail.com";
        String password = "password123";
        String confirmPassword = "password123";
        String address = "Jl. Raya No. 12, Bandung";
        LocalDate birthDate = LocalDate.of(1995, 7, 15);
        MockMultipartFile imageUrl = new MockMultipartFile("image", "profile.jpg", "image/jpeg", new byte[0]);

        UserRequest request = UserRequest.builder()
                .id(id)
                .name(name)
                .email(email)
                .password(password)
                .confirmPassword(confirmPassword)
                .address(address)
                .birthDate(birthDate)
                .imageUrl(imageUrl)
                .build();

        assertEquals(id, request.getId());
        assertEquals(name, request.getName());
        assertEquals(email, request.getEmail());
        assertEquals(password, request.getPassword());
        assertEquals(confirmPassword, request.getConfirmPassword());
        assertEquals(address, request.getAddress());
        assertEquals(birthDate, request.getBirthDate());
        assertEquals(imageUrl, request.getImageUrl());
    }

    @Test
    void testBuilder() {
        String id = "54321";
        String name = "Budi Santoso";
        String email = "budi.santoso@mail.com";
        String password = "password456";
        String confirmPassword = "password456";
        String address = "Jl. Merdeka No. 8, Jakarta";
        LocalDate birthDate = LocalDate.of(1988, 4, 25);
        MockMultipartFile imageUrl = new MockMultipartFile("image", "profile2.jpg", "image/jpeg", new byte[0]);

        UserRequest request = UserRequest.builder()
                .id(id)
                .name(name)
                .email(email)
                .password(password)
                .confirmPassword(confirmPassword)
                .address(address)
                .birthDate(birthDate)
                .imageUrl(imageUrl)
                .build();

        assertEquals(id, request.getId());
        assertEquals(name, request.getName());
        assertEquals(email, request.getEmail());
        assertEquals(password, request.getPassword());
        assertEquals(confirmPassword, request.getConfirmPassword());
        assertEquals(address, request.getAddress());
        assertEquals(birthDate, request.getBirthDate());
        assertEquals(imageUrl, request.getImageUrl());
    }

    @Test
    void testNoArgsConstructor() {
        UserRequest request = new UserRequest();
        assertNull(request.getId());
        assertNull(request.getName());
        assertNull(request.getEmail());
        assertNull(request.getPassword());
        assertNull(request.getConfirmPassword());
        assertNull(request.getAddress());
        assertNull(request.getBirthDate());
        assertNull(request.getImageUrl());
    }

    @Test
    void testAllArgsConstructor() {
        String id = "67890";
        String name = "Cahyo Prasetyo";
        String email = "cahyo.prasetyo@mail.com";
        String password = "password789";
        String confirmPassword = "password789";
        String address = "Jl. Sudirman No. 18, Jakarta";
        LocalDate birthDate = LocalDate.of(1987, 11, 5);
        MockMultipartFile imageUrl = new MockMultipartFile("image", "profile3.jpg", "image/jpeg", new byte[0]);

        UserRequest request = new UserRequest(id, name, email, password, confirmPassword, address, birthDate, imageUrl);

        assertEquals(id, request.getId());
        assertEquals(name, request.getName());
        assertEquals(email, request.getEmail());
        assertEquals(password, request.getPassword());
        assertEquals(confirmPassword, request.getConfirmPassword());
        assertEquals(address, request.getAddress());
        assertEquals(birthDate, request.getBirthDate());
        assertEquals(imageUrl, request.getImageUrl());
    }
}
