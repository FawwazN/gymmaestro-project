package com.gymmaestro.api.model.request;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class SearchMemberRequestTest {

    @Test
    void testSearchMemberRequest() {
        SearchMemberRequest searchMemberRequest = SearchMemberRequest.builder()
                .page(1)
                .size(10)
                .sortBy("name")
                .direction("asc")
                .name("Andi")
                .email("andi@example.com")
                .address("Jl. Merdeka No. 12, Yogyakarta")
                .birthDate(LocalDate.of(1995, 5, 20))
                .isActive(true)
                .joinDate(LocalDate.of(2020, 1, 1))
                .expiredDate(LocalDate.of(2025, 1, 1))
                .build();

        assertEquals(1, searchMemberRequest.getPage());
        assertEquals(10, searchMemberRequest.getSize());
        assertEquals("name", searchMemberRequest.getSortBy());
        assertEquals("asc", searchMemberRequest.getDirection());
        assertEquals("Andi", searchMemberRequest.getName());
        assertEquals("andi@example.com", searchMemberRequest.getEmail());
        assertEquals("Jl. Merdeka No. 12, Yogyakarta", searchMemberRequest.getAddress());
        assertEquals(LocalDate.of(1995, 5, 20), searchMemberRequest.getBirthDate());
        assertTrue(searchMemberRequest.getIsActive());
        assertEquals(LocalDate.of(2020, 1, 1), searchMemberRequest.getJoinDate());
        assertEquals(LocalDate.of(2025, 1, 1), searchMemberRequest.getExpiredDate());
    }

    @Test
    void testBuilder() {
        SearchMemberRequest searchMemberRequest = SearchMemberRequest.builder()
                .page(2)
                .size(15)
                .sortBy("email")
                .direction("desc")
                .name("Budi")
                .email("budi@example.com")
                .address("Jl. Raya No. 15, Jakarta")
                .birthDate(LocalDate.of(1990, 3, 12))
                .isActive(false)
                .joinDate(LocalDate.of(2019, 6, 1))
                .expiredDate(LocalDate.of(2024, 6, 1))
                .build();

        assertEquals(2, searchMemberRequest.getPage());
        assertEquals(15, searchMemberRequest.getSize());
        assertEquals("email", searchMemberRequest.getSortBy());
        assertEquals("desc", searchMemberRequest.getDirection());
        assertEquals("Budi", searchMemberRequest.getName());
        assertEquals("budi@example.com", searchMemberRequest.getEmail());
        assertEquals("Jl. Raya No. 15, Jakarta", searchMemberRequest.getAddress());
        assertEquals(LocalDate.of(1990, 3, 12), searchMemberRequest.getBirthDate());
        assertFalse(searchMemberRequest.getIsActive());
        assertEquals(LocalDate.of(2019, 6, 1), searchMemberRequest.getJoinDate());
        assertEquals(LocalDate.of(2024, 6, 1), searchMemberRequest.getExpiredDate());
    }
}
