package com.gymmaestro.api.model.response;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.math.BigDecimal;
import java.util.Date;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PromoResponse {
    private Integer id;
    private String promoCode;
    private String name;
    private String description;
    private BigDecimal discount;
    private Date expiredDate;
}
