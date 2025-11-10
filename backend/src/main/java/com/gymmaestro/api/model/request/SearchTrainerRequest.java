package com.gymmaestro.api.model.request;

import com.gymmaestro.api.model.response.UserResponse;

import java.time.LocalDate;
import java.util.Date;
import lombok.*;

import java.time.LocalTime;
import java.util.Date;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SearchTrainerRequest {
    private Integer page;
    private Integer size;
    private String sortBy;
    private String direction;

    private Integer capacity;
    private String name;
    private String email;
    private String address;
    private LocalDate birthDate;
    private String id_user;
}
