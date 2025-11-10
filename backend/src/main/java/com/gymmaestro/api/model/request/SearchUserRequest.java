package com.gymmaestro.api.model.request;

import lombok.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Date;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SearchUserRequest {
    private Integer page;
    private Integer size;
    private String sortBy;
    private String direction;

    private String name;
    private String email;
    private String address;
    private LocalDate birthDate;
    private String role;
}
