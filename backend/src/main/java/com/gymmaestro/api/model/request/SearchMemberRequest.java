package com.gymmaestro.api.model.request;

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
public class SearchMemberRequest {
    private Integer page;
    private Integer size;
    private String sortBy;
    private String direction;


    private String name;
    private String email;
    private String address;
    private LocalDate birthDate;
    private Boolean isActive;
    private LocalDate joinDate;
    private LocalDate expiredDate;
}
