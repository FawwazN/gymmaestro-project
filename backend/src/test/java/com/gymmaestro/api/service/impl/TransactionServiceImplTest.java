package com.gymmaestro.api.service.impl;

import com.gymmaestro.api.entity.*;
import com.gymmaestro.api.model.request.SearchTransactionRequest;
import com.gymmaestro.api.model.response.TransactionResponse;
import com.gymmaestro.api.repository.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionServiceImplTest {

    @Mock
    private TransactionRepository transactionRepository;

    @InjectMocks
    private TransactionServiceImpl transactionService;

    private Transaction transaction;

    @BeforeEach
    void setUp() {
        transaction = new Transaction();
        transaction.setId(1);
        transaction.setCreatedAt(new Date());
        transaction.setPaymentMethod("CASH");
        transaction.setOverallTotal(BigDecimal.valueOf(100000));
        transaction.setPaymentTotal(BigDecimal.valueOf(95000));
        transaction.setTransactionDetails(new ArrayList<>());
    }

    @Test
    void testGetAllTransactions() {
        List<Transaction> transactions = List.of(transaction);
        Page<Transaction> page = new PageImpl<>(transactions);

        SearchTransactionRequest request = new SearchTransactionRequest();
        request.setPage(1);
        request.setSize(10);
        request.setSortBy("createdAt");
        request.setDirection("DESC");

        when(transactionRepository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(page);

        Page<TransactionResponse> result = transactionService.getAll(request);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals(transaction.getId(), result.getContent().get(0).getId());
    }

    @Test
    void testGetById() {
        when(transactionRepository.findById(1)).thenReturn(java.util.Optional.of(transaction));

        TransactionResponse result = transactionService.getById(1);

        assertNotNull(result);
        assertEquals(transaction.getId(), result.getId());
    }
}
