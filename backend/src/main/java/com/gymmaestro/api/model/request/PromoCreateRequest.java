package com.gymmaestro.api.model.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.Column;
import jakarta.validation.constraints.NotBlank;
import lombok.*;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.util.Date;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PromoCreateRequest {
    @NotBlank(message = "promo code is required")
    private String promoCode;

    @NotBlank(message = "name is required")
    private String name;

    @NotBlank(message = "description is required")
    private String description;

    @NotBlank(message = "discount code is required")
    private BigDecimal discount;

    @NotBlank(message = "expired date code is required")
    @DateTimeFormat(pattern = "dd-MM-yyyy")
    private Date expiredDate;
}
