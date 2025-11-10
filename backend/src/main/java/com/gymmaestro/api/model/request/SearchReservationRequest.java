package com.gymmaestro.api.model.request;

import lombok.*;
import org.springframework.web.multipart.MultipartFile;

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
public class SearchReservationRequest {
    private Integer page;
    private Integer size;
    private String sortBy;
    private String direction;

    private String userName;
    private LocalDate date;
    private String reservationCode;
}
