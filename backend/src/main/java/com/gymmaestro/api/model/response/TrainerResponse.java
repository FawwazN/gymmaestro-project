package com.gymmaestro.api.model.response;

import lombok.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.Date;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class TrainerResponse {
    private Integer id;
    private UserResponse user;
    private String bio;
    private Integer capacity;
    private Date createdAt;
}
