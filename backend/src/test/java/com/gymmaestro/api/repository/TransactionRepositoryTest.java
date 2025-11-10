package com.gymmaestro.api.repository;

import com.gymmaestro.api.entity.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@SpringBootTest
class TransactionRepositoryTest {

    @Autowired
    private TransactionRepository transactionRepository;

    @Mock
    private TransactionRepository transactionRepositoryMock;

    private Transaction transaction;
    private Reservation reservation;
    private Member member;
    private Promo promo;
    private User user;

    @BeforeEach
    void setUp() {
        user = User.builder().id("user1").name("John Doe").email("johndoe@example.com").build();
        member = Member.builder().id(1).user(user).joinDate(new Date()).isActive(true).build();
        reservation = Reservation.builder().id(1).user(user).status("Active").createdAt(new Date()).build();
        promo = Promo.builder().id(1).promoCode("PROMO123").name("Discount Offer").discount(new BigDecimal("10.00")).build();

        transaction = Transaction.builder()
                .id(1)
                .member(member)
                .reservation(reservation)
                .promo(promo)
                .user(user)
                .overallTotal(new BigDecimal("100.00"))
                .paymentTotal(new BigDecimal("90.00"))
                .paymentMethod("Credit Card")
                .paymentStatus("Paid")
                .idOnlinePayment("123456")
                .createdAt(new Date())
                .updatedAt(new Date())
                .build();
    }

    @Test
    void testFindByReservation_Id() {
        when(transactionRepositoryMock.findByReservation_Id(1)).thenReturn(transaction);

        Transaction result = transactionRepositoryMock.findByReservation_Id(1);

        assertNotNull(result);
        assertEquals(1, result.getId());
        verify(transactionRepositoryMock, times(1)).findByReservation_Id(1);
    }

    @Test
    void testFindByReservation() {
        when(transactionRepositoryMock.findByReservation(reservation)).thenReturn(Arrays.asList(transaction));

        List<Transaction> result = transactionRepositoryMock.findByReservation(reservation);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(transactionRepositoryMock, times(1)).findByReservation(reservation);
    }

    @Test
    void testFindByIdOnlinePayment() {
        when(transactionRepositoryMock.findByIdOnlinePayment("123456")).thenReturn(Optional.of(transaction));

        Optional<Transaction> result = transactionRepositoryMock.findByIdOnlinePayment("123456");

        assertTrue(result.isPresent());
        assertEquals("123456", result.get().getIdOnlinePayment());
        verify(transactionRepositoryMock, times(1)).findByIdOnlinePayment("123456");
    }

    @Test
    void testFindByReservationId() {
        when(transactionRepositoryMock.findByReservationId(1)).thenReturn(Optional.of(transaction));

        Optional<Transaction> result = transactionRepositoryMock.findByReservationId(1);

        assertTrue(result.isPresent());
        assertEquals(1, result.get().getId());
        verify(transactionRepositoryMock, times(1)).findByReservationId(1);
    }

    @Test
    void testFindAllByMember() {
        when(transactionRepositoryMock.findAllByMember(member)).thenReturn(Arrays.asList(transaction));

        List<Transaction> result = transactionRepositoryMock.findAllByMember(member);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(transactionRepositoryMock, times(1)).findAllByMember(member);
    }

    @Test
    void testFindByPromo() {
        when(transactionRepositoryMock.findByPromo(promo)).thenReturn(Arrays.asList(transaction));

        List<Transaction> result = transactionRepositoryMock.findByPromo(promo);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(transactionRepositoryMock, times(1)).findByPromo(promo);
    }

    @Test
    void testFindByUser() {
        when(transactionRepositoryMock.findByUser(user)).thenReturn(Arrays.asList(transaction));

        List<Transaction> result = transactionRepositoryMock.findByUser(user);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(transactionRepositoryMock, times(1)).findByUser(user);
    }
}
