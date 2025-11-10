package com.gymmaestro.api.repository;

import com.gymmaestro.api.entity.Transaction;
import com.gymmaestro.api.entity.TransactionDetail;
import com.gymmaestro.api.entity.Session;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@SpringBootTest
class TransactionDetailRepositoryTest {

    @Autowired
    private TransactionDetailRepository transactionDetailRepository;

    @Mock
    private TransactionDetailRepository transactionDetailRepositoryMock;

    private Transaction transaction;
    private TransactionDetail transactionDetail1;
    private TransactionDetail transactionDetail2;

    @BeforeEach
    void setUp() {
        Session session = Session.builder().id(1).build();

        transaction = Transaction.builder()
                .id(1)
                .overallTotal(new BigDecimal("200.00"))
                .paymentTotal(new BigDecimal("180.00"))
                .paymentMethod("Credit Card")
                .paymentStatus("Paid")
                .idOnlinePayment("123456")
                .createdAt(new Date())
                .updatedAt(new Date())
                .build();

        transactionDetail1 = TransactionDetail.builder()
                .id(1)
                .transaction(transaction)
                .session(session)
                .description("Gym session 1")
                .subTotal(new BigDecimal("100.00"))
                .createdAt(new Date())
                .build();

        transactionDetail2 = TransactionDetail.builder()
                .id(2)
                .transaction(transaction)
                .session(session)
                .description("Gym session 2")
                .subTotal(new BigDecimal("80.00"))
                .createdAt(new Date())
                .build();
    }

    @Test
    void testFindByTransactionId() {
        when(transactionDetailRepositoryMock.findByTransactionId(1)).thenReturn(Arrays.asList(transactionDetail1, transactionDetail2));

        List<TransactionDetail> result = transactionDetailRepositoryMock.findByTransactionId(1);

        assertNotNull(result);
        assertEquals(2, result.size());
        verify(transactionDetailRepositoryMock, times(1)).findByTransactionId(1);
    }

    @Test
    void testFindAllByTransaction() {
        when(transactionDetailRepositoryMock.findAllByTransaction(transaction)).thenReturn(Arrays.asList(transactionDetail1, transactionDetail2));

        List<TransactionDetail> result = transactionDetailRepositoryMock.findAllByTransaction(transaction);

        assertNotNull(result);
        assertEquals(2, result.size());
        verify(transactionDetailRepositoryMock, times(1)).findAllByTransaction(transaction);
    }
}
