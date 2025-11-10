package com.gymmaestro.api.repository;

import com.gymmaestro.api.entity.Member;
import com.gymmaestro.api.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit.jupiter.EnabledIf;

import java.time.LocalDate;
import java.util.Date;
import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class MemberRepositoryTest {

    @Autowired
    private MemberRepository memberRepository;

    @Mock
    private MemberRepository memberRepositoryMock;

    private User user;
    private Member member;

    @BeforeEach
    void setUp() {
        user = User.builder()
                .id("123")
                .name("Budi Santoso")
                .email("budi.santoso@mail.com")
                .password("password123")
                .birthDate(LocalDate.of(1990, 5, 15))
                .address("Jalan Merdeka No. 10, Yogyakarta")
                .imageUrl("https://example.com/image.jpg")
                .build();

        member = Member.builder()
                .id(1)
                .user(user)
                .joinDate(new Date())
                .expiredDate(new Date())
                .isActive(true)
                .build();
    }

    @Test
    void testFindByUser() {
        when(memberRepositoryMock.findByUser(user)).thenReturn(member);

        Member foundMember = memberRepositoryMock.findByUser(user);

        assertNotNull(foundMember);
        assertEquals("Budi Santoso", foundMember.getUser().getName());
        assertTrue(foundMember.getIsActive());
        verify(memberRepositoryMock, times(1)).findByUser(user);
    }

    @Test
    void testFindByUserNotFound() {
        when(memberRepositoryMock.findByUser(user)).thenReturn(null);

        Member foundMember = memberRepositoryMock.findByUser(user);

        assertNull(foundMember);
        verify(memberRepositoryMock, times(1)).findByUser(user);
    }
}
