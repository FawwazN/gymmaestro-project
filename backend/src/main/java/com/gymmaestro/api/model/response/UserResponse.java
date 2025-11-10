package com.gymmaestro.api.model.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@Builder
public class UserResponse {
    private String id;
    private String name;
    private String email;
    private String address;
    private LocalDate birthDate;
    private String imageUrl;
    private String role;
}
