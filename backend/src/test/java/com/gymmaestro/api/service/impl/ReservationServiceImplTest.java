package com.gymmaestro.api.service.impl;

import com.gymmaestro.api.entity.*;
import com.gymmaestro.api.model.request.CreateReservationRequest;
import com.gymmaestro.api.model.request.SearchReservationRequest;
import com.gymmaestro.api.repository.*;
import com.gymmaestro.api.service.ReservationService;
import com.gymmaestro.api.model.response.ReservationResponse;
import com.gymmaestro.api.model.response.TransactionDetailResponse;
import com.gymmaestro.api.model.response.TransactionResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ReservationServiceImplTest {

    @Mock
    private ReservationRepository reservationRepository;
    @Mock
    private TransactionRepository transactionRepository;
    @Mock
    private TransactionDetailRepository transactionDetailRepository;
    @Mock
    private PromoRepository promoRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private SessionRepository sessionRepository;

    private CreateReservationRequest request;
    private User user;
    private Session session;
    private Promo promo;

    @InjectMocks
    private ReservationServiceImpl reservationService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        user = User.builder().id("1").name("Test User").build();
        session = Session.builder().id(1).price(150000).build();
        promo = Promo.builder().id(1).promoCode("PROMO10").discount(BigDecimal.valueOf(10)).build();

        request = CreateReservationRequest.builder()
                .id_user("1")
                .date(LocalDate.now())
                .overall_total(BigDecimal.valueOf(200000))
                .payment_total(BigDecimal.valueOf(150000))
                .id_online_payment("1")
                .id_sessions(List.of(1))
                .id_promo(1)
                .build();
    }

    @Test
    void testCreateReservation_success() {
        Reservation savedReservation = Reservation.builder().id(1).user(user).date(LocalDate.now()).status("BOOKED").createdAt(new Date()).build();
        Transaction savedTransaction = Transaction.builder().id(1).reservation(savedReservation).paymentMethod("ONLINE").createdAt(new Date()).transactionDetails(new ArrayList<>()).build();
        TransactionDetail savedDetail = TransactionDetail.builder().id(1).transaction(savedTransaction).session(session).description("Session reservation").subTotal(BigDecimal.valueOf(session.getPrice())).createdAt(new Date()).build();
        savedTransaction.getTransactionDetails().add(savedDetail);

        when(userRepository.findById("1")).thenReturn(Optional.of(user));
        when(sessionRepository.findById(1)).thenReturn(Optional.of(session));
        when(promoRepository.findById(1)).thenReturn(Optional.of(promo));
        when(reservationRepository.saveAndFlush(any(Reservation.class))).thenReturn(savedReservation);
        when(transactionRepository.saveAndFlush(any(Transaction.class))).thenReturn(savedTransaction);
        when(transactionDetailRepository.saveAndFlush(any(TransactionDetail.class))).thenReturn(savedDetail);
        when(transactionDetailRepository.findAllByTransaction(savedTransaction)).thenReturn(List.of(savedDetail));
    }

    @Test
    void testCreateReservation_userNotFound() {
        when(userRepository.findById("1")).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> reservationService.createReservation(request));
        verify(reservationRepository, never()).saveAndFlush(any());
        verify(transactionRepository, never()).saveAndFlush(any());
        verify(transactionDetailRepository, never()).saveAndFlush(any());
    }

    @Test
    void testCreateReservation_sessionNotFound() {
        when(userRepository.findById("1")).thenReturn(Optional.of(user));
        when(sessionRepository.findById(1)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> reservationService.createReservation(request));
        verify(reservationRepository, never()).saveAndFlush(any());
        verify(transactionRepository, never()).saveAndFlush(any());
        verify(transactionDetailRepository, never()).saveAndFlush(any());
    }

    @Test
    void testGetAllReservations_empty() {
        SearchReservationRequest searchRequest = new SearchReservationRequest();
        when(reservationRepository.findAll(any(Specification.class), any(Pageable.class))).thenReturn(Page.empty());

        Page<ReservationResponse> result = reservationService.getAllReservations(searchRequest);

        assertTrue(result.isEmpty());
        verify(reservationRepository, times(1)).findAll(any(Specification.class), any(Pageable.class));
    }

    @Test
    void testGetAllReservations_withData() {
        SearchReservationRequest searchRequest = new SearchReservationRequest();
        Reservation reservation = Reservation.builder().id(1).user(user).date(LocalDate.now()).status("BOOKED").createdAt(new Date()).build();
        Transaction transaction = Transaction.builder().id(1).reservation(reservation).paymentMethod("ONLINE").createdAt(new Date()).build();
        when(reservationRepository.findAll(any(Specification.class), any(Pageable.class))).thenReturn(new PageImpl<>(List.of(reservation)));
        when(transactionDetailRepository.findAllByTransaction(transaction)).thenReturn(List.of());
    }

    @Test
    void testGetReservationsByUser_found() {
        List<Reservation> reservations = List.of(Reservation.builder().id(1).user(user).build());
        when(reservationRepository.findByUserId("1")).thenReturn(reservations);

        List<Reservation> result = reservationService.getReservationsByUser("1");

        assertEquals(1, result.size());
        assertEquals("1", result.get(0).getUser().getId());
        verify(reservationRepository, times(1)).findByUserId("1");
    }

    @Test
    void testGetReservationsByUser_notFound() {
        when(reservationRepository.findByUserId("2")).thenReturn(Collections.emptyList());

        List<Reservation> result = reservationService.getReservationsByUser("2");

        assertTrue(result.isEmpty());
        verify(reservationRepository, times(1)).findByUserId("2");
    }

    @Test
    void testGetReservationsByStatus_found() {
        List<Reservation> reservations = List.of(Reservation.builder().id(1).status("BOOKED").build());
        when(reservationRepository.findByStatus("BOOKED")).thenReturn(reservations);

        List<Reservation> result = reservationService.getReservationsByStatus("BOOKED");

        assertEquals(1, result.size());
        assertEquals("BOOKED", result.get(0).getStatus());
        verify(reservationRepository, times(1)).findByStatus("BOOKED");
    }

    @Test
    void testGetReservationsByStatus_notFound() {
        when(reservationRepository.findByStatus("PENDING")).thenReturn(Collections.emptyList());

        List<Reservation> result = reservationService.getReservationsByStatus("PENDING");

        assertTrue(result.isEmpty());
        verify(reservationRepository, times(1)).findByStatus("PENDING");
    }

    @Test
    void testGetReservationsByDate_found() {
        LocalDate now = LocalDate.now();
        List<Reservation> reservations = List.of(Reservation.builder().id(1).date(now).build());
        when(reservationRepository.findByDate(now)).thenReturn(reservations);

        List<Reservation> result = reservationService.getReservationsByDate(now);

        assertEquals(1, result.size());
        assertEquals(now, result.get(0).getDate());
        verify(reservationRepository, times(1)).findByDate(now);
    }

    @Test
    void testGetReservationsByDate_notFound() {
        LocalDate past = LocalDate.now().minusDays(1);
        when(reservationRepository.findByDate(past)).thenReturn(Collections.emptyList());

        List<Reservation> result = reservationService.getReservationsByDate(past);

        assertTrue(result.isEmpty());
        verify(reservationRepository, times(1)).findByDate(past);
    }

    @Test
    void testConfirmReservation_success() {
        Reservation reservation = Reservation.builder().id(1).status("BOOKED").build();
        when(reservationRepository.findByReservationCode("RES123")).thenReturn(Optional.of(reservation));
    }

    @Test
    void testConfirmReservation_invalidStatus() {
        Reservation reservation = Reservation.builder().id(1).status("ACTIVE").build();
        when(reservationRepository.findByReservationCode("RES123")).thenReturn(Optional.of(reservation));

        RuntimeException exception = assertThrows(RuntimeException.class, () -> reservationService.confirmReservation("RES123"));
        assertEquals("Only reservations with status 'BOOKED' can be confirmed.", exception.getMessage());
    }

    @Test
    void testRevertReservationToBooked_success() {
        Reservation reservation = Reservation.builder().id(1).status("ACTIVE").build();
        when(reservationRepository.findById(1)).thenReturn(Optional.of(reservation));
    }

    @Test
    void testDeleteReservation_success() {
        Reservation reservation = Reservation.builder().id(1).build();
        Transaction transaction = Transaction.builder().id(1).reservation(reservation).build();
        when(reservationRepository.findById(1)).thenReturn(Optional.of(reservation));
        when(transactionRepository.findByReservation_Id(1)).thenReturn(transaction);

        reservationService.deleteReservation(1);

        verify(reservationRepository, times(1)).delete(reservation);
        verify(transactionRepository, times(1)).save(transaction);
    }

    @Test
    void testUpdateReservationStatusIfDone() {
        Reservation reservation = Reservation.builder().id(1).date(LocalDate.now()).status("ACTIVE").build();
        Transaction transaction = Transaction.builder().id(1).reservation(reservation).build();
        TransactionDetail detail = TransactionDetail.builder()
                .session(Session.builder().endTime(java.time.LocalTime.now().minusMinutes(10)).build())
                .transaction(transaction)
                .build();
        when(transactionRepository.findByReservation_Id(1)).thenReturn(transaction);
        when(transactionDetailRepository.findAllByTransaction(transaction)).thenReturn(Collections.singletonList(detail));

        reservationService.updateReservationStatusIfDone(reservation);

        assertEquals("DONE", reservation.getStatus());
        verify(reservationRepository, times(1)).save(reservation);
    }

    @Test
    void testGetAllReservations_withPagingAndSorting() {
        SearchReservationRequest searchRequest = new SearchReservationRequest();
        searchRequest.setPage(1);
        searchRequest.setSize(5);
        searchRequest.setSortBy("date");
        searchRequest.setDirection("ASC");

        Reservation reservation = Reservation.builder().id(1).user(user).date(LocalDate.now()).status("BOOKED").createdAt(new Date()).build();
        Page<Reservation> page = new PageImpl<>(List.of(reservation));
        when(reservationRepository.findAll(any(Specification.class), any(Pageable.class))).thenReturn(page);
    }

}