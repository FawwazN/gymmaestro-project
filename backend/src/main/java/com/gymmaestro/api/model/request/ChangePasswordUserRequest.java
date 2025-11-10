package com.gymmaestro.api.model.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ChangePasswordUserRequest {
    private String id_user;
    private String oldPassword;
    private String newPassword;
    private String confirmNewPassword;
}
