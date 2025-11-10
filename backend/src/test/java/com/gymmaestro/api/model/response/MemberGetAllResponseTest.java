package com.gymmaestro.api.model.response;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class MemberGetAllResponseTest {

    @Test
    void testMemberGetAllResponse() {
        MemberGetAllResponse memberResponse = MemberGetAllResponse.builder()
                .page(1)
                .size(10)
                .sortBy("name")
                .direction("asc")
                .name("Joko")
                .email("joko@example.com")
                .address("Jl. Raya No. 10, Yogyakarta")
                .birthDate(LocalDate.of(1995, 5, 20))
                .isActive(true)
                .joinDate(LocalDate.of(2022, 1, 15))
                .expiredDate(LocalDate.of(2023, 12, 31))
                .build();

        assertEquals(1, memberResponse.getPage());
        assertEquals(10, memberResponse.getSize());
        assertEquals("name", memberResponse.getSortBy());
        assertEquals("asc", memberResponse.getDirection());
        assertEquals("Joko", memberResponse.getName());
        assertEquals("joko@example.com", memberResponse.getEmail());
        assertEquals("Jl. Raya No. 10, Yogyakarta", memberResponse.getAddress());
        assertEquals(LocalDate.of(1995, 5, 20), memberResponse.getBirthDate());
        assertTrue(memberResponse.getIsActive());
        assertEquals(LocalDate.of(2022, 1, 15), memberResponse.getJoinDate());
        assertEquals(LocalDate.of(2023, 12, 31), memberResponse.getExpiredDate());
    }

    @Test
    void testBuilder() {
        MemberGetAllResponse memberResponse = MemberGetAllResponse.builder()
                .page(1)
                .size(10)
                .sortBy("name")
                .direction("asc")
                .name("Joko")
                .email("joko@example.com")
                .address("Jl. Raya No. 10, Yogyakarta")
                .birthDate(LocalDate.of(1995, 5, 20))
                .isActive(true)
                .joinDate(LocalDate.of(2022, 1, 15))
                .expiredDate(LocalDate.of(2023, 12, 31))
                .build();

        assertEquals(1, memberResponse.getPage());
        assertEquals(10, memberResponse.getSize());
        assertEquals("name", memberResponse.getSortBy());
        assertEquals("asc", memberResponse.getDirection());
        assertEquals("Joko", memberResponse.getName());
        assertEquals("joko@example.com", memberResponse.getEmail());
        assertEquals("Jl. Raya No. 10, Yogyakarta", memberResponse.getAddress());
        assertEquals(LocalDate.of(1995, 5, 20), memberResponse.getBirthDate());
        assertTrue(memberResponse.getIsActive());
        assertEquals(LocalDate.of(2022, 1, 15), memberResponse.getJoinDate());
        assertEquals(LocalDate.of(2023, 12, 31), memberResponse.getExpiredDate());
    }

    @Test
    void testNoArgsConstructor() {
        MemberGetAllResponse memberResponse = new MemberGetAllResponse();
        assertNull(memberResponse.getPage());
        assertNull(memberResponse.getSize());
        assertNull(memberResponse.getSortBy());
        assertNull(memberResponse.getDirection());
        assertNull(memberResponse.getName());
        assertNull(memberResponse.getEmail());
        assertNull(memberResponse.getAddress());
        assertNull(memberResponse.getBirthDate());
        assertNull(memberResponse.getIsActive());
        assertNull(memberResponse.getJoinDate());
        assertNull(memberResponse.getExpiredDate());
    }

    @Test
    void testAllArgsConstructor() {
        MemberGetAllResponse memberResponse = new MemberGetAllResponse(1, 10, "name", "asc", "Joko", "joko@example.com", "Jl. Raya No. 10, Yogyakarta", LocalDate.of(1995, 5, 20), true, LocalDate.of(2022, 1, 15), LocalDate.of(2023, 12, 31));

        assertEquals(1, memberResponse.getPage());
        assertEquals(10, memberResponse.getSize());
        assertEquals("name", memberResponse.getSortBy());
        assertEquals("asc", memberResponse.getDirection());
        assertEquals("Joko", memberResponse.getName());
        assertEquals("joko@example.com", memberResponse.getEmail());
        assertEquals("Jl. Raya No. 10, Yogyakarta", memberResponse.getAddress());
        assertEquals(LocalDate.of(1995, 5, 20), memberResponse.getBirthDate());
        assertTrue(memberResponse.getIsActive());
        assertEquals(LocalDate.of(2022, 1, 15), memberResponse.getJoinDate());
        assertEquals(LocalDate.of(2023, 12, 31), memberResponse.getExpiredDate());
    }
}
