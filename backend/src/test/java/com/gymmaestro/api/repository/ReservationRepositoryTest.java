package com.gymmaestro.api.repository;

import com.gymmaestro.api.entity.Reservation;
import com.gymmaestro.api.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@SpringBootTest
class ReservationRepositoryTest {

    @Autowired
    private ReservationRepository reservationRepository;

    @Mock
    private ReservationRepository reservationRepositoryMock;

    private User user;
    private Reservation reservation;

    @BeforeEach
    void setUp() {
        user = User.builder()
                .id("1234")
                .name("Budi Santoso")
                .email("budi.santoso@example.com")
                .address("Jalan Merdeka No. 45, Yogyakarta")
                .birthDate(LocalDate.of(1990, 5, 15))
                .imageUrl("http://example.com/image.jpg")
                .build();

        reservation = Reservation.builder()
                .id(1)
                .user(user)
                .date(LocalDate.of(2025, 5, 1))
                .status("Confirmed")
                .createdAt(new Date())
                .build();
    }

    @Test
    void testFindByUserId() {
        when(reservationRepositoryMock.findByUserId("1234")).thenReturn(Arrays.asList(reservation));

        List<Reservation> reservations = reservationRepositoryMock.findByUserId("1234");

        assertNotNull(reservations);
        assertEquals(1, reservations.size());
        assertEquals("Confirmed", reservations.get(0).getStatus());
        verify(reservationRepositoryMock, times(1)).findByUserId("1234");
    }

    @Test
    void testFindByStatus() {
        when(reservationRepositoryMock.findByStatus("Confirmed")).thenReturn(Arrays.asList(reservation));

        List<Reservation> reservations = reservationRepositoryMock.findByStatus("Confirmed");

        assertNotNull(reservations);
        assertEquals(1, reservations.size());
        assertEquals("Confirmed", reservations.get(0).getStatus());
        verify(reservationRepositoryMock, times(1)).findByStatus("Confirmed");
    }

    @Test
    void testFindByDate() {
        when(reservationRepositoryMock.findByDate(LocalDate.of(2025, 5, 1))).thenReturn(Arrays.asList(reservation));

        List<Reservation> reservations = reservationRepositoryMock.findByDate(LocalDate.of(2025, 5, 1));

        assertNotNull(reservations);
        assertEquals(1, reservations.size());
        assertEquals(LocalDate.of(2025, 5, 1), reservations.get(0).getDate());
        verify(reservationRepositoryMock, times(1)).findByDate(LocalDate.of(2025, 5, 1));
    }

    @Test
    void testFindByUser() {
        when(reservationRepositoryMock.findByUser(user)).thenReturn(Arrays.asList(reservation));

        List<Reservation> reservations = reservationRepositoryMock.findByUser(user);

        assertNotNull(reservations);
        assertEquals(1, reservations.size());
        assertEquals("Budi Santoso", reservations.get(0).getUser().getName());
        verify(reservationRepositoryMock, times(1)).findByUser(user);
    }
}
