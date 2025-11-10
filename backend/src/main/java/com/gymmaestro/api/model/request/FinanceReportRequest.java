package com.gymmaestro.api.model.request;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
@Builder
public class FinanceReportRequest {
    private String transactionId;
    private String memberName;
    private String transactionType;
    private BigDecimal originalAmount;
    private BigDecimal discountAmount;
    private BigDecimal finalAmount;
    private String paymentMethod;
    private Date date;
}