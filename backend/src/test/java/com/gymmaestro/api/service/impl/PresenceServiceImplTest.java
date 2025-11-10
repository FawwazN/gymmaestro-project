package com.gymmaestro.api.service.impl;

import com.gymmaestro.api.entity.Member;
import com.gymmaestro.api.entity.Presence;
import com.gymmaestro.api.entity.User;
import com.gymmaestro.api.model.request.PresenceRequest;
import com.gymmaestro.api.model.request.SearchPresenceRequest;
import com.gymmaestro.api.model.response.PresenceResponse;
import com.gymmaestro.api.repository.MemberRepository;
import com.gymmaestro.api.repository.PresenceRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PresenceServiceImplTest {

    @Mock
    private MemberRepository memberRepository;

    @Mock
    private PresenceRepository presenceRepository;

    @InjectMocks
    private PresenceServiceImpl service;

    private Member member;
    private Presence presence;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        User user = new User();
        user.setName("John Doe");
        member = Member.builder().id(1).user(user).build();

        presence = Presence.builder()
                .id(1)
                .member(member)
                .presenceDatetime(new Date())
                .build();
    }

    @Test
    void testCreatePresence_Success() {
        // Arrange
        PresenceRequest request = new PresenceRequest();
        request.setId_member(1);

        when(memberRepository.findById(1)).thenReturn(Optional.of(member));
        when(presenceRepository.findAll()).thenReturn(Collections.emptyList());
        when(presenceRepository.save(any(Presence.class))).thenReturn(presence);

        // Act
        PresenceResponse response = service.createPresence(request);

        // Assert
        assertNotNull(response);
        assertEquals(1, response.getId_member());
        assertNotNull(response.getPresenceDate());
        verify(presenceRepository).save(any(Presence.class));
    }

    @Test
    void testCreatePresence_AlreadyPresent() {
        // Arrange
        PresenceRequest request = new PresenceRequest();
        request.setId_member(1);

        when(memberRepository.findById(1)).thenReturn(Optional.of(member));
        when(presenceRepository.findAll()).thenReturn(Collections.singletonList(presence));

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            service.createPresence(request);
        });
        assertEquals("Member has already checked in today", exception.getMessage());
    }

    @Test
    void testGetAllPresence_Success() {
        // Arrange
        SearchPresenceRequest request = new SearchPresenceRequest();
        request.setPage(1);
        request.setSize(10);

        Page<Presence> presencePage = new PageImpl<>(Collections.singletonList(presence));
        when(presenceRepository.findAll(any(Specification.class), any(Pageable.class))).thenReturn(presencePage);

        // Act
        Page<PresenceResponse> response = service.getAllPresence(request);

        // Assert
        assertNotNull(response);
        assertEquals(1, response.getTotalElements());
        assertEquals(1, response.getContent().size());
    }

    @Test
    void testGetAllPresenceByDate_Success() {
        // Arrange
        Date date = new Date();
        when(presenceRepository.findAll()).thenReturn(Collections.singletonList(presence));

        // Act
        List<PresenceResponse> response = service.getAllPresenceByDate(date);

        // Assert
        assertNotNull(response);
        assertEquals(1, response.size());
        assertEquals(1, response.get(0).getId_member());
    }

    @Test
    void testGetAllPresenceByDate_NoPresence() {
        // Arrange
        Date date = new Date();
        when(presenceRepository.findAll()).thenReturn(Collections.emptyList());

        // Act
        List<PresenceResponse> response = service.getAllPresenceByDate(date);

        // Assert
        assertNotNull(response);
        assertTrue(response.isEmpty());
    }
}
