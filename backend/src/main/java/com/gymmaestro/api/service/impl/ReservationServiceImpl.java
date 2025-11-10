package com.gymmaestro.api.service.impl;

import com.gymmaestro.api.entity.*;
import com.gymmaestro.api.model.request.CreateReservationRequest;
import com.gymmaestro.api.model.request.SearchReservationRequest;
import com.gymmaestro.api.model.response.ReservationResponse;
import com.gymmaestro.api.model.response.TransactionDetailResponse;
import com.gymmaestro.api.model.response.TransactionResponse;
import com.gymmaestro.api.repository.*;
import com.gymmaestro.api.service.ReservationService;
import com.gymmaestro.api.spesification.ReservationSpecification;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Date;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReservationServiceImpl implements ReservationService {
    private final ReservationRepository reservationRepository;
    private final TransactionRepository transactionRepository;
    private final TransactionDetailRepository transactionDetailRepository;
    private final PromoRepository promoRepository;
    private final UserRepository userRepository;
    private final SessionRepository sessionRepository;
    private final RoleRepository roleRepository;

    @Override
    @Transactional
    public ReservationResponse createReservation(CreateReservationRequest request) {
        User user;
        if (request.getId_user() != null) {
            user = userRepository.findById(request.getId_user())
                    .orElseThrow(() -> new RuntimeException("User not found"));
        } else {
            String email = request.getEmail();
            user = userRepository.findByEmail(email).orElse(null);
            if (user == null) {
                user = User.builder()
                        .name(email)
                        .email(email)
                        .password("reservation")
                        .birthDate(LocalDate.now())
                        .address("-")
                        .role(getDefaultCustomerRole())
                        .build();
                userRepository.save(user);
            }
        }

        Reservation reservation = Reservation.builder()
                .user(user)
                .date(request.getDate())
                .status("BOOKED")
                .reservationCode(generateReservationCode())
                .createdAt(new Date())
                .build();

        Promo promo = request.getId_promo() != null ?
                promoRepository.findById(request.getId_promo()).orElse(null) : null;

        User cashier = request.getId_cashier() != null ?
                userRepository.findById(request.getId_cashier()).orElse(null) : null;

        Transaction transaction = Transaction.builder()
                .reservation(reservation)
                .promo(promo)
                .member(null)
                .user(request.getId_online_payment() != null ? null : cashier)
                .overallTotal(request.getOverall_total())
                .paymentTotal(request.getPayment_total())
                .paymentMethod("ONLINE")
                .paymentStatus(("SUCCESS"))
                .paymentMethod(request.getId_online_payment() != null ? "ONLINE" : "OFFLINE")
                .createdAt(new Date())
                .build();



        for (Integer sessionId : request.getId_sessions()) {
            Session session = sessionRepository.findById(sessionId)
                    .orElseThrow(() -> new RuntimeException("Session not found"));

            TransactionDetail detail = TransactionDetail.builder()
                    .transaction(transaction)
                    .session(session)
                    .description("Session reservation")
                    .subTotal(BigDecimal.valueOf(session.getPrice()))
                    .createdAt(new Date())
                    .build();

            reservationRepository.saveAndFlush(reservation);
            transactionRepository.saveAndFlush(transaction);
            transactionDetailRepository.saveAndFlush(detail);
        }

        ReservationResponse respon = mapToReservationResponse(reservation);

        return respon;
    }

    @Override
    public Page<ReservationResponse> getAllReservations(SearchReservationRequest request) {
        if (request.getPage() == null || request.getPage() <= 0) request.setPage(1);
        if (request.getSize() == null || request.getSize() <= 0) request.setSize(10);
        if (request.getSortBy() == null) request.setSortBy("createdAt");
        if (request.getDirection() == null) request.setDirection("DESC");

        Sort sort = Sort.by(Sort.Direction.fromString(request.getDirection()), request.getSortBy());
        Pageable pageable = PageRequest.of(request.getPage() - 1, request.getSize(), sort);

        Specification<Reservation> spec = ReservationSpecification.getSpecification(request);
        return reservationRepository.findAll(spec, pageable).map(this::mapToReservationResponse);
    }


    @Override
    public List<Reservation> getReservationsByUser(String userId) {
        return reservationRepository.findByUserId(userId);
    }

    @Override
    public List<Reservation> getReservationsByStatus(String status) {
        return reservationRepository.findByStatus(status);
    }

    @Override
    public List<Reservation> getReservationsByDate(LocalDate date) {
        return reservationRepository.findByDate(date);
    }

    private ReservationResponse mapToReservationResponse(Reservation reservation) {
        updateReservationStatusIfDone(reservation);

        Transaction transaction = transactionRepository.findByReservation_Id(reservation.getId());

        List<TransactionDetail> detailList = transactionDetailRepository.findAllByTransaction(transaction);

        List<TransactionDetailResponse> detailResponses = detailList.stream()
                .map(detail -> TransactionDetailResponse.builder()
                        .id(detail.getId())
                        .id_transaction(detail.getTransaction().getId())
                        .id_session(detail.getSession() != null ? detail.getSession().getId() : null)
                        .sub_total(detail.getSubTotal())
                        .build())
                .toList();

        TransactionResponse transactionResponse = TransactionResponse.builder()
                .id(transaction.getId())
                .createdAt(transaction.getCreatedAt())
                .id_member(transaction.getMember() != null ? transaction.getMember().getId() : null)
                .id_reservation(transaction.getReservation() != null ? transaction.getReservation().getId() : null )
                .id_promo(transaction.getPromo() != null ? transaction.getPromo().getId() : null)
                .id_cashier(transaction.getUser() != null ? transaction.getUser().getId() : null )
                .payment_method(transaction.getPaymentMethod())
                .overall_total(transaction.getOverallTotal())
                .payment_total(transaction.getPaymentTotal())
                .paymentStatus(transaction.getPaymentStatus())
                .transactionDetail(detailResponses)
                .build();

        return ReservationResponse.builder()
                .id(reservation.getId())
                .reservationCode(reservation.getReservationCode())
                .id_user(reservation.getUser().getId())
                .userName(reservation.getUser().getName())
                .date(reservation.getDate())
                .status(reservation.getStatus())
                .transaction(transactionResponse)
                .build();
    }

    private String generateReservationCode() {
        String characters = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        StringBuilder code = new StringBuilder();
        for (int i = 0; i < 8; i++) {
            int index = (int) (Math.random() * characters.length());
            code.append(characters.charAt(index));
        }
        return code.toString();
    }

    @Override
    @Transactional
    public ReservationResponse confirmReservation(String reservationCode) {
        Reservation reservation = reservationRepository.findByReservationCode(reservationCode)
                .orElseThrow(() -> new RuntimeException("Reservation not found with code: " + reservationCode));

        if (!"BOOKED".equalsIgnoreCase(reservation.getStatus())) {
            throw new RuntimeException("Only reservations with status 'BOOKED' can be confirmed.");
        }

        reservation.setStatus("ACTIVE");
        reservationRepository.save(reservation);

        return mapToReservationResponse(reservation);
    }

    public void updateReservationStatusIfDone(Reservation reservation) {
        Transaction transaction = transactionRepository.findByReservation_Id(reservation.getId());
        if (transaction == null) return;

        List<TransactionDetail> detailList = transactionDetailRepository.findAllByTransaction(transaction);
        if (detailList.isEmpty()) return;

        java.time.LocalTime maxEndTime = detailList.stream()
                .filter(detail -> detail.getSession() != null && detail.getSession().getEndTime() != null)
                .map(detail -> detail.getSession().getEndTime())
                .max(java.util.Comparator.naturalOrder())
                .orElse(null);

        if (maxEndTime == null) return;

        LocalDate today = LocalDate.now();
        java.time.LocalTime nowTime = java.time.LocalTime.now();

        if (reservation.getDate().isBefore(today) ||
                (reservation.getDate().isEqual(today) && nowTime.isAfter(maxEndTime))) {
            reservation.setStatus("DONE");
            reservationRepository.save(reservation);
        }
    }

    @Override
    @Transactional
    public ReservationResponse revertReservationToBooked(Integer reservationId) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new RuntimeException("Reservation not found with ID: " + reservationId));

        reservation.setStatus("BOOKED");
        reservationRepository.save(reservation);

        return mapToReservationResponse(reservation);
    }

    @Override
    @Transactional
    public void deleteReservation(Integer reservationId) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new RuntimeException("Reservation not found with ID: " + reservationId));

        Transaction transaction = transactionRepository.findByReservation_Id(reservation.getId());
        if (transaction != null) {
            transaction.setReservation(null);
            transactionRepository.save(transaction);
        }

        reservationRepository.delete(reservation);
    }

    private Role getDefaultCustomerRole() {
        return roleRepository.findByRole("USER")
                .orElseThrow(() -> new RuntimeException("Default role not found"));
    }


}
