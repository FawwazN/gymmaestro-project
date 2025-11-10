package com.gymmaestro.api.controller;

import com.gymmaestro.api.entity.Reservation;
import com.gymmaestro.api.entity.User;
import com.gymmaestro.api.model.request.CreateReservationRequest;
import com.gymmaestro.api.model.response.CommonResponse;
import com.gymmaestro.api.model.response.PagingResponse;
import com.gymmaestro.api.model.response.ReservationResponse;
import com.gymmaestro.api.model.response.TransactionResponse;
import com.gymmaestro.api.service.ReservationService;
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

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ReservationControllerTest {

    @Mock
    private ReservationService reservationService;

    @InjectMocks
    private ReservationController reservationController;

    @Test
    void createReservation_shouldReturnCreatedAndReservationResponse() {
        CreateReservationRequest request = CreateReservationRequest.builder()
                .id_user("1")
                .id_sessions(Collections.singletonList(101))
                .date(LocalDate.now())
                .overall_total(BigDecimal.valueOf(100000))
                .payment_total(BigDecimal.valueOf(100000))
                .build();
        ReservationResponse expectedResponse = ReservationResponse.builder()
                .id(1)
                .id_user("1")
                .userName("John Doe")
                .date(LocalDate.now())
                .status("PENDING")
                .transaction(new TransactionResponse())
                .build();
        when(reservationService.createReservation(request)).thenReturn(expectedResponse);

        ResponseEntity<CommonResponse<ReservationResponse>> response = reservationController.createReservation(request);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(HttpStatus.CREATED.value(), response.getBody().getStatusCode());
        assertEquals("Reservation Created Successfully", response.getBody().getMessage());
        assertEquals(expectedResponse, response.getBody().getData());
        verify(reservationService, times(1)).createReservation(request);
    }

    @Test
    void getAll_shouldReturnOkAndListOfReservationResponsesWithPagination() {
        int page = 1;
        int size = 10;
        String sortBy = "createdAt";
        String direction = "desc";
        String userName = "John";
        String reservationCode = "  1HE8D8F6";
        LocalDate date = LocalDate.now();

        List<ReservationResponse> reservationList = Arrays.asList(
                ReservationResponse.builder().id(1).id_user("1").userName("John Doe").date(date).status("APPROVED").transaction(new TransactionResponse()).build(),
                ReservationResponse.builder().id(2).id_user("2").userName("Jane Smith").date(date).status("PENDING").transaction(new TransactionResponse()).build()
        );
        Page<ReservationResponse> reservationPage = new PageImpl<>(reservationList, PageRequest.of(page - 1, size, Sort.by(Sort.Direction.fromString(direction), sortBy)), reservationList.size());

        when(reservationService.getAllReservations(any())).thenReturn(reservationPage);

        ResponseEntity<CommonResponse<List<ReservationResponse>>> response = reservationController.getAll(page, size, sortBy, direction, userName, reservationCode, date);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(HttpStatus.OK.value(), response.getBody().getStatusCode());
        assertEquals("Berhasil mengambil data reservasi", response.getBody().getMessage());
        assertEquals(reservationList, response.getBody().getData());
        assertNotNull(response.getBody().getPaging());
        assertEquals(reservationPage.getTotalPages(), response.getBody().getPaging().getTotalPages());
        assertEquals(reservationPage.getTotalElements(), response.getBody().getPaging().getTotalElement());
        assertEquals(page, response.getBody().getPaging().getPage());
        assertEquals(size, response.getBody().getPaging().getSize());
        assertEquals(reservationPage.hasNext(), response.getBody().getPaging().getHasNext());
        assertEquals(reservationPage.hasPrevious(), response.getBody().getPaging().getHasPrevious());
        verify(reservationService, times(1)).getAllReservations(any());
    }

    @Test
    void getByUser_shouldReturnOkAndListOfReservations() {
        String userId = "1";
        User mockUser = User.builder().id(userId).build();
        List<Reservation> reservations = Arrays.asList(
                Reservation.builder().id(1).user(mockUser).date(LocalDate.now()).status("APPROVED").build(),
                Reservation.builder().id(3).user(mockUser).date(LocalDate.now().plusDays(1)).status("PENDING").build()
        );
        when(reservationService.getReservationsByUser(userId)).thenReturn(reservations);

        ResponseEntity<CommonResponse<List<Reservation>>> response = reservationController.getByUser(userId);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(HttpStatus.OK.value(), response.getBody().getStatusCode());
        assertEquals("Reservations by User Retrieved", response.getBody().getMessage());
        assertEquals(reservations, response.getBody().getData());
        verify(reservationService, times(1)).getReservationsByUser(userId);
    }

    @Test
    void getByStatus_shouldReturnOkAndListOfReservations() {
        String status = "PENDING";
        List<Reservation> reservations = Collections.singletonList(
                Reservation.builder().id(2).user(User.builder().id("2").build()).date(LocalDate.now()).status(status).build()
        );
        when(reservationService.getReservationsByStatus(status)).thenReturn(reservations);

        ResponseEntity<CommonResponse<List<Reservation>>> response = reservationController.getByStatus(status);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(HttpStatus.OK.value(), response.getBody().getStatusCode());
        assertEquals("Reservations by Status Retrieved", response.getBody().getMessage());
        assertEquals(reservations, response.getBody().getData());
        verify(reservationService, times(1)).getReservationsByStatus(status);
    }

    @Test
    void getByDate_shouldReturnOkAndListOfReservations() {
        LocalDate date = LocalDate.now();
        List<Reservation> reservations = Arrays.asList(
                Reservation.builder().id(1).user(User.builder().id("1").build()).date(date).status("PENDING").build(),
                Reservation.builder().id(2).user(User.builder().id("2").build()).date(date).status("APPROVED").build()
        );
        when(reservationService.getReservationsByDate(date)).thenReturn(reservations);

        ResponseEntity<CommonResponse<List<Reservation>>> response = reservationController.getByDate(date);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(HttpStatus.OK.value(), response.getBody().getStatusCode());
        assertEquals("Reservations by Date Retrieved", response.getBody().getMessage());
        assertEquals(reservations, response.getBody().getData());
        verify(reservationService, times(1)).getReservationsByDate(date);
    }

    @Test
    void confirmReservation_shouldReturnOkAndReservationResponse() {
        String reservationCode = "1HE8D8F6";
        ReservationResponse expectedResponse = ReservationResponse.builder()
                .id(1)
                .id_user("1")
                .userName("John Doe")
                .status("ACTIVE")
                .date(LocalDate.now())
                .transaction(new TransactionResponse())
                .build();
        when(reservationService.confirmReservation(reservationCode)).thenReturn(expectedResponse);

        ResponseEntity<CommonResponse<ReservationResponse>> response = reservationController.confirmReservation(reservationCode);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(HttpStatus.OK.value(), response.getBody().getStatusCode());
        assertEquals("Reservation confirmed successfully", response.getBody().getMessage());
        assertEquals(expectedResponse, response.getBody().getData());
        verify(reservationService, times(1)).confirmReservation(reservationCode);
    }

    @Test
    void revertReservation_shouldReturnOkAndReservationResponse() {
        Integer reservationId = 1;
        ReservationResponse expectedResponse = ReservationResponse.builder()
                .id(reservationId)
                .status("BOOKED")
                .build();
        when(reservationService.revertReservationToBooked(reservationId)).thenReturn(expectedResponse);

        ResponseEntity<CommonResponse<ReservationResponse>> response = reservationController.revertReservation(reservationId);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(HttpStatus.OK.value(), response.getBody().getStatusCode());
        assertEquals("Reservation Status Reverted to BOOKED", response.getBody().getMessage());
        assertEquals(expectedResponse, response.getBody().getData());
        verify(reservationService, times(1)).revertReservationToBooked(reservationId);
    }

    @Test
    void deleteReservation_shouldReturnOk() {
        Integer reservationId = 1;
        doNothing().when(reservationService).deleteReservation(reservationId);

        ResponseEntity<CommonResponse<ReservationResponse>> response = reservationController.deleteReservation(reservationId);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(HttpStatus.OK.value(), response.getBody().getStatusCode());
        assertEquals("Reservation Deleted Successfully", response.getBody().getMessage());
        verify(reservationService, times(1)).deleteReservation(reservationId);
    }

}