package com.gymmaestro.api.model.request;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.Date;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ExtendMemberRequest {
    private Integer id_member;
    private Integer id_promo;
    private BigDecimal overall_total;
    private BigDecimal payment_total;
    private String id_online_payment;
}
