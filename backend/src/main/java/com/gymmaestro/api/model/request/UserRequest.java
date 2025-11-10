package com.gymmaestro.api.model.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UserRequest {
    private String id;
    private String name;
    private String email;
    private String password;
    private String confirmPassword;
    private String address;
    private LocalDate birthDate;
    private MultipartFile imageUrl;
}
