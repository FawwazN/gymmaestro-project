package com.gymmaestro.api.model.response;

import lombok.*;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ReservationResponse {
    private Integer id;
    private String reservationCode;
    private String id_user;
    private String userName;
    private LocalDate date;
    private String status;
    private TransactionResponse transaction;
}
