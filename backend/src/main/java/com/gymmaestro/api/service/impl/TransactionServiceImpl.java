package com.gymmaestro.api.service.impl;

import com.gymmaestro.api.entity.Transaction;
import com.gymmaestro.api.model.request.SearchTransactionRequest;
import com.gymmaestro.api.model.response.TransactionDetailResponse;
import com.gymmaestro.api.model.response.TransactionResponse;
import com.gymmaestro.api.repository.TransactionRepository;
import com.gymmaestro.api.service.TransactionService;
import com.gymmaestro.api.spesification.TransactionSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TransactionServiceImpl implements TransactionService {

    private final TransactionRepository transactionRepository;

    @Override
    public Page<TransactionResponse> getAll(SearchTransactionRequest request) {
        if (request.getPage() <= 0) request.setPage(1);

        Sort sort = Sort.by(Sort.Direction.fromString(request.getDirection()), request.getSortBy());
        Pageable pageable = PageRequest.of(request.getPage() - 1, request.getSize(), sort);
        Specification<Transaction> specification = TransactionSpecification.getSpecification(request);

        return transactionRepository.findAll(specification, pageable)
                .map(transaction -> TransactionResponse.builder()
                        .id(transaction.getId())
                        .createdAt(transaction.getCreatedAt())
                        .id_member(transaction.getMember() != null ? transaction.getMember().getId() : null)
                        .id_reservation(transaction.getReservation() != null ? transaction.getReservation().getId() : null)
                        .id_promo(transaction.getPromo() != null ? transaction.getPromo().getId() : null)
                        .id_cashier(transaction.getUser() != null ? transaction.getUser().getId() : null)
                        .id_online_payment(transaction.getIdOnlinePayment())
                        .payment_method(transaction.getPaymentMethod())
                        .overall_total(transaction.getOverallTotal())
                        .payment_total(transaction.getPaymentTotal())
                        .paymentStatus(transaction.getPaymentStatus())
                        .transactionDetail(transaction.getTransactionDetails() != null ?
                                transaction.getTransactionDetails().stream()
                                        .map(detail -> TransactionDetailResponse.builder()
                                                .id(detail.getId())
                                                .id_transaction(detail.getTransaction().getId())
                                                .id_session(detail.getSession() != null ? detail.getSession().getId() : null)
                                                .sub_total(detail.getSubTotal())
                                                .build())
                                        .collect(Collectors.toList()) : null)
                        .build());
    }

    @Override
    public TransactionResponse getById(Integer id) {
        Transaction transaction = transactionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Transaction not found"));

        return TransactionResponse.builder()
                .id(transaction.getId())
                .createdAt(transaction.getCreatedAt())
                .id_member(transaction.getMember() != null ? transaction.getMember().getId() : null)
                .id_reservation(transaction.getReservation() != null ? transaction.getReservation().getId() : null)
                .id_promo(transaction.getPromo() != null ? transaction.getPromo().getId() : null)
                .id_cashier(transaction.getUser() != null ? transaction.getUser().getId() : null)
                .id_online_payment(transaction.getIdOnlinePayment())
                .payment_method(transaction.getPaymentMethod())
                .overall_total(transaction.getOverallTotal())
                .payment_total(transaction.getPaymentTotal())
                .paymentStatus(transaction.getPaymentStatus())
                .transactionDetail(transaction.getTransactionDetails() != null ?
                        transaction.getTransactionDetails().stream()
                                .map(detail -> TransactionDetailResponse.builder()
                                        .id(detail.getId())
                                        .id_transaction(detail.getTransaction().getId())
                                        .id_session(detail.getSession() != null ? detail.getSession().getId() : null)
                                        .sub_total(detail.getSubTotal())
                                        .build())
                                .collect(Collectors.toList()) : null)
                .build();
    }
}
