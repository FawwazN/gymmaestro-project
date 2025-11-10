package com.gymmaestro.api.service;

import com.gymmaestro.api.entity.Transaction;
import com.gymmaestro.api.model.request.PaymentRequest;
import com.gymmaestro.api.repository.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PaymentServiceTest {

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private RestTemplate restTemplate;

    @InjectMocks
    private PaymentService paymentService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        paymentService = new PaymentService(transactionRepository, restTemplate);
        ReflectionTestUtils.setField(paymentService, "MIDTRANS_API_URL", "https://api.sandbox.midtrans.com/v2/charge");
        ReflectionTestUtils.setField(paymentService, "MIDTRANS_SERVER_KEY", "dummy-server-key");
    }

    @Test
    void createPayment_successfulBankTransfer() {
        // Arrange
        Integer trxId = 123;
        PaymentRequest request = new PaymentRequest();
        request.setTransactionId(trxId);
        request.setPaymentType("bank_transfer");

        Transaction trx = new Transaction();
        trx.setId(trxId);
        trx.setPaymentTotal(new BigDecimal("150000"));

        when(transactionRepository.findById(trxId)).thenReturn(Optional.of(trx));

        Map<String, Object> midtransResponse = new HashMap<>();
        midtransResponse.put("transaction_id", "midtrans-trx-123");
        midtransResponse.put("payment_type", "bank_transfer");
        midtransResponse.put("transaction_status", "pending");

        ResponseEntity<Map<String, Object>> responseEntity = new ResponseEntity<>(midtransResponse, HttpStatus.OK);

        when(restTemplate.exchange(
                eq("https://api.sandbox.midtrans.com/v2/charge"),
                eq(HttpMethod.POST),
                any(HttpEntity.class),
                ArgumentMatchers.<ParameterizedTypeReference<Map<String, Object>>>any()
        )).thenReturn(responseEntity);

        // Act
        String result = paymentService.createPayment(request);

        // Assert
        assertTrue(result.contains("midtrans-trx-123"));
        verify(transactionRepository).save(any(Transaction.class));
    }

    @Test
    void createPayment_transactionNotFound_shouldThrow() {
        // Arrange
        Integer trxId = 999;
        PaymentRequest request = new PaymentRequest();
        request.setTransactionId(trxId);
        request.setPaymentType("bank_transfer");

        when(transactionRepository.findById(trxId)).thenReturn(Optional.empty());

        // Act & Assert
        RuntimeException ex = assertThrows(RuntimeException.class, () ->
                paymentService.createPayment(request));

        assertTrue(ex.getMessage().contains("tidak ditemukan"));
    }

    @Test
    void createPayment_invalidPaymentType_shouldThrow() {
        // Arrange
        Integer trxId = 456;
        PaymentRequest request = new PaymentRequest();
        request.setTransactionId(trxId);
        request.setPaymentType("invalid_type");

        Transaction trx = new Transaction();
        trx.setId(trxId);
        trx.setPaymentTotal(new BigDecimal("100000"));

        when(transactionRepository.findById(trxId)).thenReturn(Optional.of(trx));

        // Act & Assert
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                paymentService.createPayment(request));

        assertTrue(ex.getMessage().contains("Metode pembayaran tidak dikenali"));
    }
    @Test
    void createPayment_successfulGopay() {
        // Arrange
        Integer trxId = 234;
        PaymentRequest request = new PaymentRequest();
        request.setTransactionId(trxId);
        request.setPaymentType("gopay");

        Transaction trx = new Transaction();
        trx.setId(trxId);
        trx.setPaymentTotal(new BigDecimal("200000"));

        when(transactionRepository.findById(trxId)).thenReturn(Optional.of(trx));

        Map<String, Object> midtransResponse = new HashMap<>();
        midtransResponse.put("transaction_id", "gopay-trx-234");
        midtransResponse.put("payment_type", "gopay");
        midtransResponse.put("transaction_status", "pending");

        ResponseEntity<Map<String, Object>> responseEntity = new ResponseEntity<>(midtransResponse, HttpStatus.OK);

        when(restTemplate.exchange(
                eq("https://api.sandbox.midtrans.com/v2/charge"),
                eq(HttpMethod.POST),
                any(HttpEntity.class),
                ArgumentMatchers.<ParameterizedTypeReference<Map<String, Object>>>any()
        )).thenReturn(responseEntity);

        // Act
        String result = paymentService.createPayment(request);

        // Assert
        assertTrue(result.contains("gopay-trx-234"));
        verify(transactionRepository).save(any(Transaction.class));
    }

    @Test
    void createPayment_successfulQris() {
        // Arrange
        Integer trxId = 345;
        PaymentRequest request = new PaymentRequest();
        request.setTransactionId(trxId);
        request.setPaymentType("qris");

        Transaction trx = new Transaction();
        trx.setId(trxId);
        trx.setPaymentTotal(new BigDecimal("175000"));

        when(transactionRepository.findById(trxId)).thenReturn(Optional.of(trx));

        Map<String, Object> midtransResponse = new HashMap<>();
        midtransResponse.put("transaction_id", "qris-trx-345");
        midtransResponse.put("payment_type", "qris");
        midtransResponse.put("transaction_status", "pending");

        ResponseEntity<Map<String, Object>> responseEntity = new ResponseEntity<>(midtransResponse, HttpStatus.OK);

        when(restTemplate.exchange(
                eq("https://api.sandbox.midtrans.com/v2/charge"),
                eq(HttpMethod.POST),
                any(HttpEntity.class),
                ArgumentMatchers.<ParameterizedTypeReference<Map<String, Object>>>any()
        )).thenReturn(responseEntity);

        // Act
        String result = paymentService.createPayment(request);

        // Assert
        assertTrue(result.contains("qris-trx-345"));
        verify(transactionRepository).save(any(Transaction.class));
    }
    @Test
    void createPayment_successfulEchannel() {
        // Arrange
        Integer trxId = 456;
        PaymentRequest request = new PaymentRequest();
        request.setTransactionId(trxId);
        request.setPaymentType("echannel");

        Transaction trx = new Transaction();
        trx.setId(trxId);
        trx.setPaymentTotal(new BigDecimal("300000"));

        when(transactionRepository.findById(trxId)).thenReturn(Optional.of(trx));

        Map<String, Object> midtransResponse = new HashMap<>();
        midtransResponse.put("transaction_id", "echannel-trx-456");
        midtransResponse.put("payment_type", "echannel");
        midtransResponse.put("transaction_status", "pending");

        ResponseEntity<Map<String, Object>> responseEntity = new ResponseEntity<>(midtransResponse, HttpStatus.OK);

        when(restTemplate.exchange(
                eq("https://api.sandbox.midtrans.com/v2/charge"),
                eq(HttpMethod.POST),
                any(HttpEntity.class),
                ArgumentMatchers.<ParameterizedTypeReference<Map<String, Object>>>any()
        )).thenReturn(responseEntity);

        // Act
        String result = paymentService.createPayment(request);

        // Assert
        assertTrue(result.contains("echannel-trx-456"));
        verify(transactionRepository).save(any(Transaction.class));
    }

    @Test
    void createPayment_successfulCreditCard() {
        // Arrange
        Integer trxId = 567;
        PaymentRequest request = new PaymentRequest();
        request.setTransactionId(trxId);
        request.setPaymentType("credit_card");

        Transaction trx = new Transaction();
        trx.setId(trxId);
        trx.setPaymentTotal(new BigDecimal("350000"));

        when(transactionRepository.findById(trxId)).thenReturn(Optional.of(trx));

        Map<String, Object> midtransResponse = new HashMap<>();
        midtransResponse.put("transaction_id", "creditcard-trx-567");
        midtransResponse.put("payment_type", "credit_card");
        midtransResponse.put("transaction_status", "pending");

        ResponseEntity<Map<String, Object>> responseEntity = new ResponseEntity<>(midtransResponse, HttpStatus.OK);

        when(restTemplate.exchange(
                eq("https://api.sandbox.midtrans.com/v2/charge"),
                eq(HttpMethod.POST),
                any(HttpEntity.class),
                ArgumentMatchers.<ParameterizedTypeReference<Map<String, Object>>>any()
        )).thenReturn(responseEntity);

        // Act
        String result = paymentService.createPayment(request);

        // Assert
        assertTrue(result.contains("creditcard-trx-567"));
        verify(transactionRepository).save(any(Transaction.class));
    }
    @Test
    void createPayment_shouldThrowException_whenMidtransResponseIsNull() {
        // Arrange
        Integer trxId = 789;
        PaymentRequest request = new PaymentRequest();
        request.setTransactionId(trxId);
        request.setPaymentType("gopay");

        Transaction trx = new Transaction();
        trx.setId(trxId);
        trx.setPaymentTotal(new BigDecimal("200000"));

        when(transactionRepository.findById(trxId)).thenReturn(Optional.of(trx));

        ResponseEntity<Map<String, Object>> responseEntity = new ResponseEntity<>(null, HttpStatus.OK);

        when(restTemplate.exchange(
                anyString(),
                eq(HttpMethod.POST),
                any(HttpEntity.class),
                ArgumentMatchers.<ParameterizedTypeReference<Map<String, Object>>>any()
        )).thenReturn(responseEntity);

        // Act + Assert
        RuntimeException ex = assertThrows(RuntimeException.class, () -> {
            paymentService.createPayment(request);
        });

        assertTrue(ex.getMessage().contains("Response tidak valid"));
    }
    @Test
    void createPayment_shouldThrowException_whenPaymentTypeUnknown() {
        // Arrange
        Integer trxId = 678;
        PaymentRequest request = new PaymentRequest();
        request.setTransactionId(trxId);
        request.setPaymentType("unknown_type");

        Transaction trx = new Transaction();
        trx.setId(trxId);
        trx.setPaymentTotal(new BigDecimal("100000"));

        when(transactionRepository.findById(trxId)).thenReturn(Optional.of(trx));

        // Act + Assert
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> {
            paymentService.createPayment(request);
        });

        assertEquals("Metode pembayaran tidak dikenali: unknown_type", ex.getMessage());
    }
    @Test
    void createPayment_shouldThrowException_whenTransactionIdMissingInResponse() {
        // Arrange
        Integer trxId = 890;
        PaymentRequest request = new PaymentRequest();
        request.setTransactionId(trxId);
        request.setPaymentType("qris");

        Transaction trx = new Transaction();
        trx.setId(trxId);
        trx.setPaymentTotal(new BigDecimal("250000"));

        when(transactionRepository.findById(trxId)).thenReturn(Optional.of(trx));

        Map<String, Object> invalidResponse = new HashMap<>();
        invalidResponse.put("payment_type", "qris");
        // Missing transaction_id

        ResponseEntity<Map<String, Object>> responseEntity = new ResponseEntity<>(invalidResponse, HttpStatus.OK);

        when(restTemplate.exchange(
                anyString(),
                eq(HttpMethod.POST),
                any(HttpEntity.class),
                ArgumentMatchers.<ParameterizedTypeReference<Map<String, Object>>>any()
        )).thenReturn(responseEntity);

        // Act + Assert
        RuntimeException ex = assertThrows(RuntimeException.class, () -> {
            paymentService.createPayment(request);
        });

        assertTrue(ex.getMessage().contains("Response tidak valid"));
    }

}
