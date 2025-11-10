package com.gymmaestro.api.repository;

import com.gymmaestro.api.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;
import java.util.Optional;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Integer>, JpaSpecificationExecutor<Transaction> {
    Transaction findByReservation_Id(Integer reservationId);
    List<Transaction> findByReservation(Reservation reservation);
    Optional<Transaction> findByIdOnlinePayment(String idOnlinePayment);
    Optional<Transaction> findByReservationId(Integer reservationId);
    List<Transaction> findAllByMember(Member member);
    List<Transaction> findByPromo(Promo promo);
    List<Transaction> findByMember(Member member);
    List<Transaction> findByUser(User user);
}
