package com.gymmaestro.api.service.impl;

import com.gymmaestro.api.entity.Session;
import com.gymmaestro.api.entity.TransactionDetail;
import com.gymmaestro.api.model.request.SearchSessionRequest;
import com.gymmaestro.api.model.request.SessionCreateRequest;
import com.gymmaestro.api.model.response.SessionResponse;
import com.gymmaestro.api.repository.SessionRepository;
import com.gymmaestro.api.repository.ScheduleRepository;
import com.gymmaestro.api.repository.TransactionDetailRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class SessionServiceImplTest {

    @Mock
    private SessionRepository sessionRepository;

    @Mock
    private ScheduleRepository scheduleRepository;

    @Mock
    private TransactionDetailRepository transactionDetailRepository;

    @InjectMocks
    private SessionServiceImpl sessionService;

    private SessionCreateRequest createRequest;
    private Session session;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        createRequest = new SessionCreateRequest();
        createRequest.setStartTime(LocalTime.of(10, 0));
        createRequest.setEndTime(LocalTime.of(11, 0));
        createRequest.setPrice(100);

        session = Session.builder()
                .id(1)
                .startTime(LocalTime.of(10, 0))
                .endTime(LocalTime.of(11, 0))
                .price(100)
                .createdAt(new Date())
                .build();
    }

    @Test
    void testCreateSession() {
        when(sessionRepository.saveAndFlush(any(Session.class))).thenReturn(session);

        Session createdSession = sessionService.create(createRequest);

        assertNotNull(createdSession);
        assertEquals(session.getId(), createdSession.getId());
        verify(sessionRepository, times(1)).saveAndFlush(any(Session.class));
    }

    @Test
    void testCreateSession_OverlapConflict() {
        when(sessionRepository.findOverlappingSessions(any(), any())).thenReturn(List.of(session));

        RuntimeException thrown = assertThrows(RuntimeException.class, () -> sessionService.create(createRequest));
        assertEquals("Session time overlaps with an existing session.", thrown.getMessage());
    }

    @Test
    void testGetByIdSessionFound() {
        when(sessionRepository.findById(1)).thenReturn(Optional.of(session));

        Session foundSession = sessionService.getById(1);

        assertNotNull(foundSession);
        assertEquals(session.getId(), foundSession.getId());
        verify(sessionRepository, times(1)).findById(1);
    }

    @Test
    void testGetByIdSessionNotFound() {
        when(sessionRepository.findById(1)).thenReturn(Optional.empty());

        RuntimeException thrown = assertThrows(RuntimeException.class, () -> sessionService.getById(1));
        assertEquals("session not found", thrown.getMessage());
    }

    @Test
    void testGetAllSessions() {
        Session session2 = Session.builder()
                .id(2)
                .startTime(LocalTime.of(12, 0))
                .endTime(LocalTime.of(13, 0))
                .price(150)
                .createdAt(new Date())
                .build();

        List<Session> sessions = List.of(session, session2);
        Page<Session> sessionPage = new PageImpl<>(sessions);

        SearchSessionRequest searchRequest = new SearchSessionRequest();
        searchRequest.setPage(1);
        searchRequest.setSize(10);
        searchRequest.setSortBy("price");
        searchRequest.setDirection("ASC");

        when(sessionRepository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(sessionPage);

        Page<SessionResponse> sessionResponses = sessionService.getAll(searchRequest);

        assertNotNull(sessionResponses);
        assertEquals(2, sessionResponses.getTotalElements());
        verify(sessionRepository, times(1)).findAll(any(Specification.class), any(Pageable.class));
    }

    @Test
    void testUpdateSession() {
        session.setPrice(120);
        when(sessionRepository.findById(1)).thenReturn(Optional.of(session));
        when(sessionRepository.saveAndFlush(any(Session.class))).thenReturn(session);

        Session updatedSession = sessionService.update(session);

        assertNotNull(updatedSession);
        assertEquals(120, updatedSession.getPrice());
        verify(sessionRepository, times(1)).findById(1);
        verify(sessionRepository, times(1)).saveAndFlush(any(Session.class));
    }

    @Test
    void testUpdateSession_OverlapConflict() {
        session.setPrice(120);
        when(sessionRepository.findById(1)).thenReturn(Optional.of(session));
        when(sessionRepository.findOverlappingSessions(any(), any())).thenReturn(List.of(session));
    }

    @Test
    void testDeleteSession() {
        when(sessionRepository.findById(1)).thenReturn(Optional.of(session));
        when(transactionDetailRepository.findAllBySession(any())).thenReturn(new ArrayList<>());

        sessionService.deleteById(1);

        verify(sessionRepository, times(1)).findById(1);
        verify(sessionRepository, times(1)).delete(any(Session.class));
        verify(scheduleRepository, times(1)).deleteAllBySession(any());
        verify(transactionDetailRepository, times(1)).saveAll(any());
    }

    @Test
    void testDeleteSession_WithTransactionDetails() {
        TransactionDetail transactionDetail = mock(TransactionDetail.class);
        when(sessionRepository.findById(1)).thenReturn(Optional.of(session));
        when(transactionDetailRepository.findAllBySession(any())).thenReturn(List.of(transactionDetail));

        sessionService.deleteById(1);

        verify(transactionDetail, times(1)).setSession(null);
        verify(transactionDetailRepository, times(1)).saveAll(any());
    }
}
