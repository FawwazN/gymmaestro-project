package com.gymmaestro.api.controller;

import com.gymmaestro.api.model.request.SearchTransactionRequest;
import com.gymmaestro.api.model.response.CommonResponse;
import com.gymmaestro.api.model.response.PagingResponse;
import com.gymmaestro.api.model.response.TransactionResponse;
import com.gymmaestro.api.service.TransactionService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class TransactionControllerTest {

    @Mock
    private TransactionService transactionService;

    @InjectMocks
    private TransactionController transactionController;

    @Test
    void getAll_shouldReturnOkAndListOfTransactionsWithPagination() {
        int page = 1;
        int size = 10;
        String sortBy = "id";
        String direction = "asc";
        String transactionType = "member";
        Date date = new Date();

        List<TransactionResponse> transactionList = Arrays.asList(
                TransactionResponse.builder().id(1).createdAt(new Date()).overall_total(BigDecimal.valueOf(100000)).payment_total(BigDecimal.valueOf(100000)).build(),
                TransactionResponse.builder().id(2).createdAt(new Date()).overall_total(BigDecimal.valueOf(200000)).payment_total(BigDecimal.valueOf(200000)).build()
        );
        Page<TransactionResponse> transactionPage = new PageImpl<>(transactionList, PageRequest.of(page - 1, size, Sort.by(Sort.Direction.fromString(direction), sortBy)), transactionList.size());

        when(transactionService.getAll(any())).thenReturn(transactionPage);

        ResponseEntity<CommonResponse<List<TransactionResponse>>> response = transactionController.getAll(page, size, sortBy, direction, transactionType, date);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(HttpStatus.OK.value(), response.getBody().getStatusCode());
        assertEquals("Success get transaction list", response.getBody().getMessage());
        assertEquals(transactionList, response.getBody().getData());
        assertNotNull(response.getBody().getPaging());
        assertEquals(transactionPage.getTotalPages(), response.getBody().getPaging().getTotalPages());
        assertEquals(transactionPage.getTotalElements(), response.getBody().getPaging().getTotalElement());
        assertEquals(page, response.getBody().getPaging().getPage());
        assertEquals(size, response.getBody().getPaging().getSize());
        assertEquals(transactionPage.hasNext(), response.getBody().getPaging().getHasNext());
        assertEquals(transactionPage.hasPrevious(), response.getBody().getPaging().getHasPrevious());
        verify(transactionService, times(1)).getAll(any());
    }

    @Test
    void getById_shouldReturnOkAndTransaction() {
        Integer id = 1;
        TransactionResponse transactionResponse = TransactionResponse.builder()
                .id(id)
                .createdAt(new Date())
                .overall_total(BigDecimal.valueOf(150000))
                .payment_total(BigDecimal.valueOf(150000))
                .build();

        when(transactionService.getById(id)).thenReturn(transactionResponse);

        ResponseEntity<CommonResponse<TransactionResponse>> response = transactionController.getById(id);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(HttpStatus.OK.value(), response.getBody().getStatusCode());
        assertEquals("Success get transaction", response.getBody().getMessage());
        assertEquals(transactionResponse, response.getBody().getData());
        assertNull(response.getBody().getPaging());
        verify(transactionService, times(1)).getById(id);
    }
}
