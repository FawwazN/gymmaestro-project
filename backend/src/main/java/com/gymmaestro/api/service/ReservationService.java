package com.gymmaestro.api.service;

import com.gymmaestro.api.entity.Reservation;
import com.gymmaestro.api.model.request.CreateReservationRequest;
import com.gymmaestro.api.model.request.SearchReservationRequest;
import com.gymmaestro.api.model.response.ReservationResponse;
import org.springframework.data.domain.Page;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;

public interface ReservationService {
    ReservationResponse createReservation(CreateReservationRequest request);
    Page<ReservationResponse> getAllReservations(SearchReservationRequest request);

    List<Reservation> getReservationsByUser(String userId);
    List<Reservation> getReservationsByStatus(String status);
    List<Reservation> getReservationsByDate(LocalDate date);
    ReservationResponse confirmReservation(String reservationCode);
    ReservationResponse revertReservationToBooked(Integer reservationId);
    void deleteReservation(Integer reservationId);
}
