package com.gymmaestro.api.model.request;

import lombok.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;


@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CreateTrainerRequest {
    private String name;
    private String email;
    private String password;
    private String confirmPassword;
    private LocalDate birthDate;
    private String address;
    private MultipartFile imageUrl;
    private String bio;
    private Integer capacity;
}
