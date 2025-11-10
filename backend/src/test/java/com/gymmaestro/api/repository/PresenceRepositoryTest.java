package com.gymmaestro.api.repository;

import com.gymmaestro.api.entity.Member;
import com.gymmaestro.api.entity.Presence;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Date;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class PresenceRepositoryTest {

    @Autowired
    private PresenceRepository presenceRepository;

    @Mock
    private PresenceRepository presenceRepositoryMock;

    private Member member;
    private Presence presence;

    @BeforeEach
    void setUp() {
        member = Member.builder()
                .id(1)
                .user(null)
                .joinDate(new Date())
                .expiredDate(new Date())
                .isActive(true)
                .build();

        presence = Presence.builder()
                .id(1)
                .member(member)
                .presenceDatetime(new Date())
                .build();
    }

    @Test
    void testDeleteByMember() {
        doNothing().when(presenceRepositoryMock).deleteByMember(member);

        presenceRepositoryMock.deleteByMember(member);

        verify(presenceRepositoryMock, times(1)).deleteByMember(member);
    }
}
