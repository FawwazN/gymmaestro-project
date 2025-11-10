package com.gymmaestro.api.model.request;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Date;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CreateReservationRequest {
    private String id_user;
    private String email;
    private List<Integer> id_sessions;
    private LocalDate date;
    private Integer id_promo;
    private String id_cashier;
    private BigDecimal overall_total;
    private BigDecimal payment_total;
    private String id_online_payment;
}
