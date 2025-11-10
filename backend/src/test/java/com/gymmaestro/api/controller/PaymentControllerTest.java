package com.gymmaestro.api.controller;

import com.gymmaestro.api.entity.Transaction;
import com.gymmaestro.api.model.request.PaymentRequest;
import com.gymmaestro.api.repository.TransactionRepository;
import com.gymmaestro.api.service.PaymentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Date;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class PaymentControllerTest {

    @InjectMocks
    private PaymentController controller;

    @Mock
    private PaymentService paymentService;

    @Mock
    private TransactionRepository transactionRepository;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void createPayment_success() {
        PaymentRequest request = new PaymentRequest();
        request.setTransactionId(1);
        request.setPaymentType("bank_transfer");

        Transaction trx = new Transaction();
        trx.setId(1);

        when(paymentService.createPayment(request)).thenReturn("dummy_payment_token");
        when(transactionRepository.findById(1)).thenReturn(Optional.of(trx));
        when(transactionRepository.save(any(Transaction.class))).thenReturn(trx);

        ResponseEntity<String> response = controller.createPayment(request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("dummy_payment_token", response.getBody());
        verify(transactionRepository).save(any(Transaction.class));
    }

    @Test
    void createPayment_transactionNotFound() {
        PaymentRequest request = new PaymentRequest();
        request.setTransactionId(999);

        when(paymentService.createPayment(request)).thenReturn("dummy_payment_token");
        when(transactionRepository.findById(999)).thenReturn(Optional.empty());

        ResponseEntity<String> response = controller.createPayment(request);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertTrue(response.getBody().contains("Transaction not found"));
    }

    @Test
    void midtransCallback_success() {
        Transaction trx = new Transaction();
        trx.setId(1);

        when(transactionRepository.findByIdOnlinePayment("ORDER123")).thenReturn(Optional.of(trx));
        when(transactionRepository.save(any(Transaction.class))).thenReturn(trx);

        Map<String, Object> payload = Map.of(
                "order_id", "ORDER123",
                "transaction_status", "settlement"
        );

        ResponseEntity<?> response = controller.midtransCallback(payload);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("OK", response.getBody());
        verify(transactionRepository).save(any(Transaction.class));
    }

    @Test
    void midtransCallback_transactionNotFound() {
        Map<String, Object> payload = Map.of(
                "order_id", "ORDER999",
                "transaction_status", "cancel"
        );

        when(transactionRepository.findByIdOnlinePayment("ORDER999")).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> {
            controller.midtransCallback(payload);
        });
    }
}