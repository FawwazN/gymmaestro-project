package com.gymmaestro.api.controller;

import com.gymmaestro.api.entity.Session;
import com.gymmaestro.api.model.request.SessionCreateRequest;
import com.gymmaestro.api.model.request.SearchSessionRequest;
import com.gymmaestro.api.model.response.CommonResponse;
import com.gymmaestro.api.model.response.PagingResponse;
import com.gymmaestro.api.model.response.SessionResponse;
import com.gymmaestro.api.service.SessionService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.LocalTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SessionControllerTest {

    @Mock
    private SessionService sessionService;

    @InjectMocks
    private SessionController sessionController;

    @Test
    void createNewSession_shouldReturnCreatedAndSessionData() {
        SessionCreateRequest request = SessionCreateRequest.builder()
                .startTime(LocalTime.of(9, 0))
                .endTime(LocalTime.of(10, 0))
                .price(50000)
                .build();
        Session newSession = Session.builder()
                .id(1)
                .startTime(LocalTime.of(9, 0))
                .endTime(LocalTime.of(10, 0))
                .price(50000)
                .createdAt(new Date())
                .build();
        when(sessionService.create(request)).thenReturn(newSession);

        ResponseEntity<CommonResponse<Session>> response = sessionController.createNewSession(request);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(HttpStatus.CREATED.value(), response.getBody().getStatusCode());
        assertEquals("Succesfully Created Session", response.getBody().getMessage());
        assertEquals(newSession, response.getBody().getData());
        verify(sessionService, times(1)).create(request);
    }

    @Test
    void getSessionById_shouldReturnOkAndSessionData() {
        Integer sessionId = 1;
        Session session = Session.builder()
                .id(sessionId)
                .startTime(LocalTime.of(10, 0))
                .endTime(LocalTime.of(11, 0))
                .price(60000)
                .createdAt(new Date())
                .build();
        when(sessionService.getById(sessionId)).thenReturn(session);

        ResponseEntity<Session> response = sessionController.getSessionById(sessionId);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(session, response.getBody());
        verify(sessionService, times(1)).getById(sessionId);
    }

    @Test
    void updateSession_shouldReturnCreatedAndUpdatedSessionData() {
        Session sessionToUpdate = Session.builder()
                .id(1)
                .startTime(LocalTime.of(11, 0))
                .endTime(LocalTime.of(12, 0))
                .price(75000)
                .createdAt(new Date())
                .build();
        when(sessionService.update(sessionToUpdate)).thenReturn(sessionToUpdate);

        ResponseEntity<CommonResponse<Session>> response = sessionController.updateSession(sessionToUpdate);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(HttpStatus.OK.value(), response.getBody().getStatusCode());
        assertEquals("Succesfully Updated Session", response.getBody().getMessage());
        assertEquals(sessionToUpdate, response.getBody().getData());
        verify(sessionService, times(1)).update(sessionToUpdate);
    }

    @Test
    void deleteById_shouldReturnOkAndSuccessMessage() {
        Integer sessionIdToDelete = 1;
        doNothing().when(sessionService).deleteById(sessionIdToDelete);

        ResponseEntity<String> response = sessionController.deleteById(sessionIdToDelete);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Succesfully Delete Session", response.getBody());
        verify(sessionService, times(1)).deleteById(sessionIdToDelete);
    }

    @Test
    void getAll_shouldReturnOkAndListOfSessionResponsesWithPagination() {
        Integer page = 1;
        Integer size = 10;
        String sortBy = "startTime";
        String direction = "asc";
        LocalTime startTimeFilter = LocalTime.of(9, 0);
        LocalTime endTimeFilter = LocalTime.of(11, 0);
        Integer priceFilter = 50000;

        List<SessionResponse> sessionList = Arrays.asList(
                SessionResponse.builder().id(1).startTime(LocalTime.of(9, 0)).endTime(LocalTime.of(10, 0)).price(50000).build(),
                SessionResponse.builder().id(2).startTime(LocalTime.of(10, 0)).endTime(LocalTime.of(11, 0)).price(60000).build()
        );
        Page<SessionResponse> sessionPage = new PageImpl<>(sessionList, PageRequest.of(page - 1, size, Sort.by(Sort.Direction.fromString(direction), sortBy)), sessionList.size());

        when(sessionService.getAll(any())).thenReturn(sessionPage);

        ResponseEntity<CommonResponse<List<SessionResponse>>> response = sessionController.getAll(page, size, sortBy, direction, startTimeFilter, endTimeFilter, priceFilter);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(HttpStatus.OK.value(), response.getBody().getStatusCode());
        assertEquals("Succes Get Session", response.getBody().getMessage());
        assertEquals(sessionList, response.getBody().getData());
        assertNotNull(response.getBody().getPaging());
        assertEquals(sessionPage.getTotalPages(), response.getBody().getPaging().getTotalPages());
        assertEquals(sessionPage.getTotalElements(), response.getBody().getPaging().getTotalElement());
        assertEquals(page, response.getBody().getPaging().getPage());
        assertEquals(size, response.getBody().getPaging().getSize());
        assertEquals(sessionPage.hasNext(), response.getBody().getPaging().getHasNext());
        assertEquals(sessionPage.hasPrevious(), response.getBody().getPaging().getHasPrevious());
        verify(sessionService, times(1)).getAll(any());
    }
}