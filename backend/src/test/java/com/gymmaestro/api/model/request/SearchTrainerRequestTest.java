package com.gymmaestro.api.model.request;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class SearchTrainerRequestTest {

    @Test
    void testSearchTrainerRequest() {
        LocalDate tanggalLahir = LocalDate.of(1990, 8, 17);

        SearchTrainerRequest request = SearchTrainerRequest.builder()
                .page(1)
                .size(10)
                .sortBy("name")
                .direction("asc")
                .capacity(20)
                .name("Agus Santoso")
                .email("agus.santoso@gymmaestro.id")
                .address("Jl. Merdeka No.10, Jakarta")
                .birthDate(tanggalLahir)
                .id_user("USR123")
                .build();

        assertEquals(1, request.getPage());
        assertEquals(10, request.getSize());
        assertEquals("name", request.getSortBy());
        assertEquals("asc", request.getDirection());
        assertEquals(20, request.getCapacity());
        assertEquals("Agus Santoso", request.getName());
        assertEquals("agus.santoso@gymmaestro.id", request.getEmail());
        assertEquals("Jl. Merdeka No.10, Jakarta", request.getAddress());
        assertEquals(tanggalLahir, request.getBirthDate());
        assertEquals("USR123", request.getId_user());
    }

    @Test
    void testBuilder() {
        LocalDate tanggalLahir = LocalDate.of(1985, 5, 25);

        SearchTrainerRequest request = SearchTrainerRequest.builder()
                .page(2)
                .size(15)
                .sortBy("email")
                .direction("desc")
                .capacity(25)
                .name("Budi Santoso")
                .email("budi.santoso@gymmaestro.id")
                .address("Jl. Pahlawan No.5, Surabaya")
                .birthDate(tanggalLahir)
                .id_user("USR456")
                .build();

        assertEquals(2, request.getPage());
        assertEquals(15, request.getSize());
        assertEquals("email", request.getSortBy());
        assertEquals("desc", request.getDirection());
        assertEquals(25, request.getCapacity());
        assertEquals("Budi Santoso", request.getName());
        assertEquals("budi.santoso@gymmaestro.id", request.getEmail());
        assertEquals("Jl. Pahlawan No.5, Surabaya", request.getAddress());
        assertEquals(tanggalLahir, request.getBirthDate());
        assertEquals("USR456", request.getId_user());
    }
}
