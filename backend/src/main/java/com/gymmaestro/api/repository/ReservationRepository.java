package com.gymmaestro.api.repository;

import com.gymmaestro.api.entity.Reservation;
import com.gymmaestro.api.entity.User;
import com.gymmaestro.api.model.response.ReservationResponse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Integer>, JpaSpecificationExecutor<Reservation> {
    List<Reservation> findByUserId(String userId);
    List<Reservation> findByStatus(String status);
    List<Reservation> findByDate(LocalDate date);
    List<Reservation> findByUser(User user);
    Optional<Reservation> findByReservationCode(String reservationCode);
}
