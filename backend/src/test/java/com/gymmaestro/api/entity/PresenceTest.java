package com.gymmaestro.api.entity;

import org.junit.jupiter.api.Test;

import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

class PresenceTest {

    @Test
    void testPresenceBuilder() {
        User user = User.builder()
                .id("usr789")
                .name("Siti Nurhaliza")
                .email("siti@gymmaestro.id")
                .password("sandi123")
                .birthDate(java.time.LocalDate.of(1990, 8, 15))
                .address("Jl. Malioboro No.5, Yogyakarta")
                .imageUrl("https://cdn.gymmaestro.id/images/siti.jpg")
                .role(Role.builder().id(2).role("Member").build())
                .build();

        Member member = Member.builder()
                .id(100)
                .user(user)
                .joinDate(new Date())
                .expiredDate(new Date(System.currentTimeMillis() + 86400000L * 30)) // 30 hari
                .isActive(true)
                .build();

        Date presenceDate = new Date();

        Presence presence = Presence.builder()
                .id(1)
                .member(member)
                .presenceDatetime(presenceDate)
                .build();

        assertEquals(1, presence.getId());
        assertEquals("Siti Nurhaliza", presence.getMember().getUser().getName());
        assertEquals(presenceDate, presence.getPresenceDatetime());
        assertTrue(presence.getMember().getIsActive());
    }
}
