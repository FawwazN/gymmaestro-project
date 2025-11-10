package com.gymmaestro.api.model.response;

import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class TransactionDetailResponse {
    private Integer id;
    private Integer id_transaction;
    private Integer id_session;
    private BigDecimal sub_total;
}
