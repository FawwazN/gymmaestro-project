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
public class MemberGetAllResponse {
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
