package com.gymmaestro.api.entity;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

class MemberTest {

    @Test
    void testMemberBuilder() {
        Role role = Role.builder().id(1).role("Member").build();

        User user = User.builder()
                .id("abc123")
                .name("Budi Santoso")
                .email("budi@gymmaestro.id")
                .password("rahasia")
                .birthDate(LocalDate.of(1995, 5, 20))
                .address("Jl. Merdeka No.10, Jakarta")
                .imageUrl("https://cdn.gymmaestro.id/images/budi.jpg")
                .role(role)
                .build();

        Date joinDate = new Date();
        Date expiredDate = new Date(joinDate.getTime() + 30L * 24 * 60 * 60 * 1000); // 30 hari

        Member member = Member.builder()
                .id(1)
                .user(user)
                .joinDate(joinDate)
                .expiredDate(expiredDate)
                .isActive(true)
                .build();

        assertEquals(1, member.getId());
        assertEquals("Budi Santoso", member.getUser().getName());
        assertTrue(member.getIsActive());
        assertNotNull(member.getJoinDate());
        assertNotNull(member.getExpiredDate());
    }
}
