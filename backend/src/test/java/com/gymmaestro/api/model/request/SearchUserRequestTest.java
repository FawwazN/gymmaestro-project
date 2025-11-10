package com.gymmaestro.api.model.request;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class SearchUserRequestTest {

    @Test
    void testSearchUserRequest() {
        LocalDate tanggalLahir = LocalDate.of(1995, 8, 17);

        SearchUserRequest request = SearchUserRequest.builder()
                .page(1)
                .size(25)
                .sortBy("name")
                .direction("asc")
                .name("Budi Santoso")
                .email("budi.santoso@example.com")
                .address("Jl. Merdeka No.10, Bandung")
                .birthDate(tanggalLahir)
                .role("Admin")
                .build();

        assertEquals(1, request.getPage());
        assertEquals(25, request.getSize());
        assertEquals("name", request.getSortBy());
        assertEquals("asc", request.getDirection());
        assertEquals("Budi Santoso", request.getName());
        assertEquals("budi.santoso@example.com", request.getEmail());
        assertEquals("Jl. Merdeka No.10, Bandung", request.getAddress());
        assertEquals(tanggalLahir, request.getBirthDate());
        assertEquals("Admin", request.getRole());
    }

    @Test
    void testBuilder() {
        LocalDate tanggalLahir = LocalDate.of(1992, 6, 5);

        SearchUserRequest request = SearchUserRequest.builder()
                .page(2)
                .size(30)
                .sortBy("email")
                .direction("desc")
                .name("Sarah Putri")
                .email("sarah.putri@example.com")
                .address("Jl. Sudirman No.45, Jakarta")
                .birthDate(tanggalLahir)
                .role("User")
                .build();

        assertEquals(2, request.getPage());
        assertEquals(30, request.getSize());
        assertEquals("email", request.getSortBy());
        assertEquals("desc", request.getDirection());
        assertEquals("Sarah Putri", request.getName());
        assertEquals("sarah.putri@example.com", request.getEmail());
        assertEquals("Jl. Sudirman No.45, Jakarta", request.getAddress());
        assertEquals(tanggalLahir, request.getBirthDate());
        assertEquals("User", request.getRole());
    }
}
