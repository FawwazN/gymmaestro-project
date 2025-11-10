package com.gymmaestro.api.controller;

import com.gymmaestro.api.model.request.CreateScheduleRequest;
import com.gymmaestro.api.model.request.SearchScheduleRequest;
import com.gymmaestro.api.model.request.UpdateScheduleRequest;
import com.gymmaestro.api.model.response.CommonResponse;
import com.gymmaestro.api.model.response.PagingResponse;
import com.gymmaestro.api.model.response.ScheduleResponse;
import com.gymmaestro.api.service.ScheduleService;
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
class ScheduleControllerTest {

    @Mock
    private ScheduleService scheduleService;

    @InjectMocks
    private ScheduleController scheduleController;

    @Test
    void requestTrainer_shouldReturnOkAndScheduleResponse() {
        CreateScheduleRequest request = CreateScheduleRequest.builder()
                .id_member(1)
                .id_trainer(2)
                .id_session(3)
                .day("Monday")
                .build();
        ScheduleResponse expectedResponse = ScheduleResponse.builder()
                .id(1)
                .id_member(1)
                .member_name("Member One")
                .id_trainer(2)
                .trainer_name("Trainer Two")
                .id_session(3)
                .day("Monday")
                .status("REQUESTED")
                .build();
        when(scheduleService.requestCreateSchedule(request)).thenReturn(expectedResponse);

        ResponseEntity<CommonResponse<ScheduleResponse>> response = scheduleController.requestTrainer(request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(200, response.getBody().getStatusCode());
        assertEquals("Request schedule successfully", response.getBody().getMessage());
        assertEquals(expectedResponse, response.getBody().getData());
        verify(scheduleService, times(1)).requestCreateSchedule(request);
    }

    @Test
    void approveMember_shouldReturnOkAndScheduleResponse() {
        Integer scheduleId = 1;
        ScheduleResponse expectedResponse = ScheduleResponse.builder()
                .id(scheduleId)
                .id_member(1)
                .member_name("Member One")
                .id_trainer(2)
                .trainer_name("Trainer Two")
                .id_session(3)
                .day("Monday")
                .status("PENDING_APPROVAL")
                .build();
        when(scheduleService.approvedMember(scheduleId)).thenReturn(expectedResponse);

        ResponseEntity<CommonResponse<ScheduleResponse>> response = scheduleController.approveMember(scheduleId);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(200, response.getBody().getStatusCode());
        assertEquals("Approve schedule successfully", response.getBody().getMessage());
        assertEquals(expectedResponse, response.getBody().getData());
        verify(scheduleService, times(1)).approvedMember(scheduleId);
    }

    @Test
    void requestSchedule_shouldReturnOkAndScheduleResponse() {
        UpdateScheduleRequest request = UpdateScheduleRequest.builder()
                .id(1)
                .id_session(4)
                .day("Wednesday")
                .build();
        ScheduleResponse expectedResponse = ScheduleResponse.builder()
                .id(1)
                .id_member(1)
                .member_name("Member One")
                .id_trainer(2)
                .trainer_name("Trainer Two")
                .id_session(4)
                .day("Wednesday")
                .status("RESCHEDULE_REQUESTED")
                .build();
        when(scheduleService.requestSessionSchedule(request)).thenReturn(expectedResponse);

        ResponseEntity<CommonResponse<ScheduleResponse>> response = scheduleController.requestSchedule(request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(200, response.getBody().getStatusCode());
        assertEquals("Request schedule successfully", response.getBody().getMessage());
        assertEquals(expectedResponse, response.getBody().getData());
        verify(scheduleService, times(1)).requestSessionSchedule(request);
    }

    @Test
    void approveSchedule_shouldReturnOkAndScheduleResponse() {
        Integer scheduleId = 1;
        ScheduleResponse expectedResponse = ScheduleResponse.builder()
                .id(scheduleId)
                .id_member(1)
                .member_name("Member One")
                .id_trainer(2)
                .trainer_name("Trainer Two")
                .id_session(4)
                .day("Wednesday")
                .status("APPROVED")
                .build();
        when(scheduleService.approvedSessionSchedule(scheduleId)).thenReturn(expectedResponse);

        ResponseEntity<CommonResponse<ScheduleResponse>> response = scheduleController.approveSchedule(scheduleId);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(200, response.getBody().getStatusCode());
        assertEquals("Approve schedule successfully", response.getBody().getMessage());
        assertEquals(expectedResponse, response.getBody().getData());
        verify(scheduleService, times(1)).approvedSessionSchedule(scheduleId);
    }

    @Test
    void rejectRequest_shouldReturnOkAndScheduleResponse() {
        Integer scheduleId = 1;
        ScheduleResponse expectedResponse = ScheduleResponse.builder()
                .id(scheduleId)
                .id_member(1)
                .member_name("Member One")
                .id_trainer(2)
                .trainer_name("Trainer Two")
                .id_session(3)
                .day("Monday")
                .status("REJECTED")
                .build();
        when(scheduleService.rejectRequest(scheduleId)).thenReturn(expectedResponse);

        ResponseEntity<CommonResponse<ScheduleResponse>> response = scheduleController.rejectRequest(scheduleId);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(200, response.getBody().getStatusCode());
        assertEquals("Reject schedule successfully", response.getBody().getMessage());
        assertEquals(expectedResponse, response.getBody().getData());
        verify(scheduleService, times(1)).rejectRequest(scheduleId);
    }

    @Test
    void update_shouldReturnOkAndScheduleResponse() {
        UpdateScheduleRequest request = UpdateScheduleRequest.builder()
                .id(1)
                .id_session(5)
                .day("Friday")
                .build();
        ScheduleResponse expectedResponse = ScheduleResponse.builder()
                .id(1)
                .id_member(1)
                .member_name("Member One")
                .id_trainer(2)
                .trainer_name("Trainer Two")
                .id_session(5)
                .day("Friday")
                .status("APPROVED")
                .build();
        when(scheduleService.update(request)).thenReturn(expectedResponse);

        ResponseEntity<CommonResponse<ScheduleResponse>> response = scheduleController.update(request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(200, response.getBody().getStatusCode());
        assertEquals("Schedule updated successfully", response.getBody().getMessage());
        assertEquals(expectedResponse, response.getBody().getData());
        verify(scheduleService, times(1)).update(request);
    }

    @Test
    void getAll_shouldReturnOkAndListOfScheduleResponsesWithPagination() {
        int page = 1;
        int size = 10;
        String sortBy = "createdAt";
        String direction = "desc";
        Integer id_member = 1;
        Integer id_trainer = 1;
        String day = "Monday";
        String status = "APPROVED";

        List<ScheduleResponse> scheduleList = Arrays.asList(
                ScheduleResponse.builder().id(1).id_member(1).member_name("Member One").id_trainer(2).trainer_name("Trainer Two").id_session(3).day("Monday").status("APPROVED").build(),
                ScheduleResponse.builder().id(2).id_member(3).member_name("Member Three").id_trainer(4).trainer_name("Trainer Four").id_session(5).day("Tuesday").status("PENDING").build()
        );
        Page<ScheduleResponse> schedulePage = new PageImpl<>(scheduleList, PageRequest.of(page - 1, size, Sort.by(Sort.Direction.fromString(direction), sortBy)), scheduleList.size());

        when(scheduleService.getAll(any())).thenReturn(schedulePage);

        ResponseEntity<CommonResponse<List<ScheduleResponse>>> response = scheduleController.getAll(page, size, sortBy, direction, id_member, id_trainer, day, status);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(HttpStatus.OK.value(), response.getBody().getStatusCode());
        assertEquals("Successfully retrieved schedule data", response.getBody().getMessage());
        assertEquals(scheduleList, response.getBody().getData());
        assertNotNull(response.getBody().getPaging());
        assertEquals(schedulePage.getTotalPages(), response.getBody().getPaging().getTotalPages());
        assertEquals(schedulePage.getTotalElements(), response.getBody().getPaging().getTotalElement());
        assertEquals(page, response.getBody().getPaging().getPage());
        assertEquals(size, response.getBody().getPaging().getSize());
        assertEquals(schedulePage.hasNext(), response.getBody().getPaging().getHasNext());
        assertEquals(schedulePage.hasPrevious(), response.getBody().getPaging().getHasPrevious());
        verify(scheduleService, times(1)).getAll(any());
    }

    @Test
    void getById_shouldReturnOkAndScheduleResponse() {
        Integer scheduleId = 1;
        ScheduleResponse expectedResponse = ScheduleResponse.builder()
                .id(scheduleId)
                .id_member(1)
                .member_name("Member One")
                .id_trainer(2)
                .trainer_name("Trainer Two")
                .id_session(3)
                .day("Monday")
                .status("APPROVED")
                .startTime(LocalTime.of(9, 0))
                .endTime(LocalTime.of(10, 0))
                .createdAt(new Date())
                .build();
        when(scheduleService.getById(scheduleId)).thenReturn(expectedResponse);

        ResponseEntity<CommonResponse<ScheduleResponse>> response = scheduleController.getById(scheduleId);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(200, response.getBody().getStatusCode());
        assertEquals("Schedule detail", response.getBody().getMessage());
        assertEquals(expectedResponse, response.getBody().getData());
        verify(scheduleService, times(1)).getById(scheduleId);
    }

    @Test
    void delete_shouldReturnOkAndSuccessMessage() {
        Integer scheduleId = 1;
        doNothing().when(scheduleService).delete(scheduleId);

        ResponseEntity<CommonResponse<Void>> response = scheduleController.delete(scheduleId);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(200, response.getBody().getStatusCode());
        assertEquals("Schedule deleted successfully", response.getBody().getMessage());
        assertNull(response.getBody().getData());
        verify(scheduleService, times(1)).delete(scheduleId);
    }

    @Test
    void createSchedule_shouldReturnOkAndScheduleResponse() {
        CreateScheduleRequest request = CreateScheduleRequest.builder()
                .id_member(3)
                .id_trainer(4)
                .id_session(5)
                .day("Tuesday")
                .build();
        ScheduleResponse expectedResponse = ScheduleResponse.builder()
                .id(3)
                .id_member(3)
                .member_name("Member Three")
                .id_trainer(4)
                .trainer_name("Trainer Four")
                .id_session(5)
                .day("Tuesday")
                .status("APPROVED")
                .build();
        when(scheduleService.createSchedule(request)).thenReturn(expectedResponse);

        ResponseEntity<CommonResponse<ScheduleResponse>> response = scheduleController.createSchedule(request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(200, response.getBody().getStatusCode());
        assertEquals("Schedule created successfully", response.getBody().getMessage());
        assertEquals(expectedResponse, response.getBody().getData());
        verify(scheduleService, times(1)).createSchedule(request);
    }
}