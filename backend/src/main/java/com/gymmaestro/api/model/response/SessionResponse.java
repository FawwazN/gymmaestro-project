package com.gymmaestro.api.model.response;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalTime;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.math.BigDecimal;
import java.util.Date;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SessionResponse {
    private Integer id;
    private LocalTime startTime;
    private LocalTime endTime;
    private Integer price;
}
