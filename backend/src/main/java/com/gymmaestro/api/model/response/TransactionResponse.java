package com.gymmaestro.api.model.response;

import lombok.*;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class TransactionResponse {
    private Integer id;
    private Date createdAt;
    private Integer id_member;
    private Integer id_reservation;
    private Integer id_promo;
    private String id_cashier;
    private String id_online_payment;
    private String payment_method;
    private BigDecimal overall_total;
    private BigDecimal payment_total;
    private String paymentStatus;
    private List<TransactionDetailResponse> transactionDetail;
}
