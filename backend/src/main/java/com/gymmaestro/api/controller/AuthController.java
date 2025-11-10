package com.gymmaestro.api.controller;

import com.gymmaestro.api.entity.User;
import com.gymmaestro.api.model.request.AuthRequest;
import com.gymmaestro.api.model.request.ChangePasswordUserRequest;
import com.gymmaestro.api.model.request.UserRequest;
import com.gymmaestro.api.model.response.ApiResponse;
import com.gymmaestro.api.model.response.AuthResponse;
import com.gymmaestro.api.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "API untuk login, refresh token, dan registrasi user/admin")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    @Operation(
            summary = "Login",
            description = "Autentikasi user menggunakan email dan password. Mengembalikan JWT access token dan refresh token."
    )
    public ApiResponse<AuthResponse> login(@RequestBody AuthRequest request) {
        return authService.login(request);
    }

    @PostMapping("/refresh-token")
    @Operation(
            summary = "Refresh Token",
            description = "Mengembalikan access token baru menggunakan refresh token yang valid."
    )
    public ApiResponse<AuthResponse> refreshToken(@RequestBody String refreshToken) {
        return authService.refreshToken(refreshToken);
    }

    @PostMapping("/register/admin")
    @Operation(
            summary = "Register Admin",
            description = "Mendaftarkan user baru dengan role ADMIN."
    )
    public ApiResponse<User> registerAdmin(@ModelAttribute UserRequest request) {
        return authService.registerAdmin(request);
    }

    @PostMapping("/register/user")
    @Operation(
            summary = "Register User",
            description = "Mendaftarkan user baru dengan role sesuai input (misalnya MEMBER)."
    )
    public ApiResponse<User> registerUser(@ModelAttribute UserRequest request) {
        return authService.registerUser(request);
    }

    @PostMapping("/register/cashier")
    @Operation(
            summary = "Register Cashier",
            description = "Mendaftarkan user baru dengan role CASHIER."
    )
    public ApiResponse<User> registerCashier(@ModelAttribute UserRequest request) {
        return authService.registerCashier(request);
    }

    @PostMapping("/change-password")
    @Operation(
            summary = "Change Password",
            description = "Mengubah password user jika password lama cocok dan konfirmasi password benar."
    )
    public ApiResponse<String> changePassword(@ModelAttribute ChangePasswordUserRequest request) {
        return authService.changePassword(request);
    }

    @PostMapping("/verify-email")
    @Operation(summary = "Verify email for password reset")
    public ResponseEntity<ApiResponse<String>> verifyEmail(@RequestParam String email) {
        return ResponseEntity.ok(authService.verifyEmail(email));
    }

    @PostMapping("/reset-password")
    @Operation(summary = "Reset password with verified email")
    public ResponseEntity<ApiResponse<String>> resetPassword(
            @RequestParam String email,
            @RequestParam String newPassword,
            @RequestParam String confirmPassword) {
        return ResponseEntity.ok(authService.resetPassword(email, newPassword, confirmPassword));
    }
}
