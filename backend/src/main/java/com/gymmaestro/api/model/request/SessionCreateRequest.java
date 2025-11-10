package com.gymmaestro.api.model.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.Column;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.time.LocalTime;
import java.util.Date;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SessionCreateRequest {
    @NotBlank(message = "start time is required")
    private LocalTime startTime;

    @NotBlank(message = "end time is required")
    private LocalTime endTime;

    @NotBlank(message = "price is required")
    private Integer price;
}
