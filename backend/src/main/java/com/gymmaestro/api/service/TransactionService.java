package com.gymmaestro.api.service;

import com.gymmaestro.api.model.request.SearchTransactionRequest;
import com.gymmaestro.api.model.response.TransactionResponse;
import org.springframework.data.domain.Page;

public interface TransactionService {
    Page<TransactionResponse> getAll(SearchTransactionRequest request);
    TransactionResponse getById(Integer id);
}