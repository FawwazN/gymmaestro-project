package com.gymmaestro.api.controller;

import com.gymmaestro.api.model.request.SearchTransactionRequest;
import com.gymmaestro.api.model.response.CommonResponse;
import com.gymmaestro.api.model.response.PagingResponse;
import com.gymmaestro.api.model.response.TransactionResponse;
import com.gymmaestro.api.service.TransactionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/api/v1/transaction")
@RequiredArgsConstructor
@Tag(name = "Transaction", description = "API untuk mengelola transaction")
public class TransactionController {
    private final TransactionService transactionService;


    @Operation(summary = "List Semua Transaction", description = "Mengambil semua transaction dengan filtering. untuk transactionType, ada member & reservation")
    @PreAuthorize("isAuthenticated()")
    @GetMapping
    public ResponseEntity<CommonResponse<List<TransactionResponse>>> getAll(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction,
            @RequestParam(required = false) String transactionType,
            @RequestParam(required = false)
            @DateTimeFormat(pattern = "yyyy-MM-dd") Date date

    ) {
        SearchTransactionRequest request = SearchTransactionRequest.builder()
                .page(page)
                .size(size)
                .sortBy(sortBy)
                .direction(direction)
                .transactionType(transactionType)
                .date(date)
                .build();

        Page<TransactionResponse> transactions = transactionService.getAll(request);

        PagingResponse paging = PagingResponse.builder()
                .page(transactions.getNumber() + 1)
                .size(transactions.getSize())
                .totalPages(transactions.getTotalPages())
                .totalElement(transactions.getTotalElements())
                .hasNext(transactions.hasNext())
                .hasPrevious(transactions.hasPrevious())
                .build();

        CommonResponse<List<TransactionResponse>> response = CommonResponse.<List<TransactionResponse>>builder()
                .statusCode(HttpStatus.OK.value())
                .message("Success get transaction list")
                .data(transactions.getContent())
                .paging(paging)
                .build();

        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Ambil Transaction berdasarkan ID", description = "Mengambil detail transaksi berdasarkan ID")
    @PreAuthorize("isAuthenticated()")
    @GetMapping("/{id}")
    public ResponseEntity<CommonResponse<TransactionResponse>> getById(@PathVariable Integer id) {
        TransactionResponse trx = transactionService.getById(id);

        CommonResponse<TransactionResponse> response = CommonResponse.<TransactionResponse>builder()
                .statusCode(HttpStatus.OK.value())
                .message("Success get transaction")
                .data(trx)
                .build();

        return ResponseEntity.ok(response);
    }
}

