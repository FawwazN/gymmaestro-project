package com.gymmaestro.api.controller;

import com.gymmaestro.api.entity.Role;
import com.gymmaestro.api.entity.User;
import com.gymmaestro.api.model.request.AuthRequest;
import com.gymmaestro.api.model.request.ChangePasswordUserRequest;
import com.gymmaestro.api.model.request.UserRequest;
import com.gymmaestro.api.model.response.ApiResponse;
import com.gymmaestro.api.model.response.AuthResponse;
import com.gymmaestro.api.service.AuthService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    @Mock
    private AuthService authService;

    @InjectMocks
    private AuthController authController;

    @Test
    void login_shouldReturnApiResponseWithAuthResponse() {
        AuthRequest request = new AuthRequest();
        request.setEmail("test@example.com");
        request.setPassword("password");
        AuthResponse expectedResponse = new AuthResponse("accessToken", "refreshToken", "1", "Test User", "test@example.com", "MEMBER");
        ApiResponse<AuthResponse> apiResponse = ApiResponse.<AuthResponse>builder()
                .success(true)
                .message("Login successful")
                .data(expectedResponse)
                .build();
        when(authService.login(request)).thenReturn(apiResponse);

        ApiResponse<AuthResponse> response = authController.login(request);

        assertEquals(apiResponse, response);
        assertTrue(response.isSuccess());
        assertEquals("Login successful", response.getMessage());
        assertEquals(expectedResponse, response.getData());
        verify(authService, times(1)).login(request);
    }

    @Test
    void refreshToken_shouldReturnApiResponseWithNewAuthResponse() {
        String refreshToken = "validRefreshToken";
        AuthResponse expectedResponse = new AuthResponse("newAccessToken", "newRefreshToken", "1", "Test User", "test@example.com", "MEMBER");
        ApiResponse<AuthResponse> apiResponse = ApiResponse.<AuthResponse>builder()
                .success(true)
                .message("Token refreshed successfully")
                .data(expectedResponse)
                .build();
        when(authService.refreshToken(refreshToken)).thenReturn(apiResponse);

        ApiResponse<AuthResponse> response = authController.refreshToken(refreshToken);

        assertEquals(apiResponse, response);
        assertTrue(response.isSuccess());
        assertEquals("Token refreshed successfully", response.getMessage());
        assertEquals(expectedResponse, response.getData());
        verify(authService, times(1)).refreshToken(refreshToken);
    }

    @Test
    void registerAdmin_shouldReturnApiResponseWithUser() {
        MultipartFile mockImage = new MockMultipartFile("image", "image.png", "image/png", "some image".getBytes());
        UserRequest request = UserRequest.builder()
                .name("Admin User")
                .email("admin@example.com")
                .password("password")
                .confirmPassword("password")
                .address("Admin Address")
                .birthDate(LocalDate.of(1990, 1, 1))
                .imageUrl(mockImage)
                .build();
        User expectedUser = User.builder()
                .id("1")
                .name("Admin User")
                .email("admin@example.com")
                .password("encodedPassword")
                .address("Admin Address")
                .birthDate(LocalDate.of(1990, 1, 1))
                .imageUrl("uploads/some_image.png") // Asumsi path setelah upload
                .role(new Role(1, "ADMIN")) // Asumsi Role object
                .build();
        ApiResponse<User> apiResponse = ApiResponse.<User>builder()
                .success(true)
                .message("Admin registered successfully")
                .data(expectedUser)
                .build();
        when(authService.registerAdmin(any(UserRequest.class))).thenReturn(apiResponse);

        ApiResponse<User> response = authController.registerAdmin(request);

        assertEquals(apiResponse, response);
        assertTrue(response.isSuccess());
        assertEquals("Admin registered successfully", response.getMessage());
        assertEquals(expectedUser.getId(), response.getData().getId());
        assertEquals(expectedUser.getName(), response.getData().getName());
        assertEquals(expectedUser.getEmail(), response.getData().getEmail());
        assertEquals(expectedUser.getRole().getRole(), response.getData().getRole().getRole());
        verify(authService, times(1)).registerAdmin(any(UserRequest.class));
    }

    @Test
    void registerUser_shouldReturnApiResponseWithUser() {
        MultipartFile mockImage = new MockMultipartFile("image", "image.png", "image/png", "some image".getBytes());
        UserRequest request = UserRequest.builder()
                .name("Regular User")
                .email("user@example.com")
                .password("password")
                .confirmPassword("password")
                .address("User Address")
                .birthDate(LocalDate.of(1995, 5, 5))
                .imageUrl(mockImage)
                .build();
        User expectedUser = User.builder()
                .id("2")
                .name("Regular User")
                .email("user@example.com")
                .password("encodedPassword")
                .address("User Address")
                .birthDate(LocalDate.of(1995, 5, 5))
                .imageUrl("uploads/some_image.png") // Asumsi path setelah upload
                .role(new Role(2, "USER")) // Asumsi Role object
                .build();
        ApiResponse<User> apiResponse = ApiResponse.<User>builder()
                .success(true)
                .message("User registered successfully")
                .data(expectedUser)
                .build();
        when(authService.registerUser(any(UserRequest.class))).thenReturn(apiResponse);

        ApiResponse<User> response = authController.registerUser(request);

        assertEquals(apiResponse, response);
        assertTrue(response.isSuccess());
        assertEquals("User registered successfully", response.getMessage());
        assertEquals(expectedUser.getId(), response.getData().getId());
        assertEquals(expectedUser.getName(), response.getData().getName());
        assertEquals(expectedUser.getEmail(), response.getData().getEmail());
        assertEquals(expectedUser.getRole().getRole(), response.getData().getRole().getRole());
        verify(authService, times(1)).registerUser(any(UserRequest.class));
    }

    @Test
    void registerCashier_shouldReturnApiResponseWithUser() {
        MultipartFile mockImage = new MockMultipartFile("image", "image.png", "image/png", "some image".getBytes());
        UserRequest request = UserRequest.builder()
                .name("Cashier User")
                .email("cashier@example.com")
                .password("password")
                .confirmPassword("password")
                .address("Cashier Address")
                .birthDate(LocalDate.of(2000, 10, 10))
                .imageUrl(mockImage)
                .build();
        User expectedUser = User.builder()
                .id("3")
                .name("Cashier User")
                .email("cashier@example.com")
                .password("encodedPassword")
                .address("Cashier Address")
                .birthDate(LocalDate.of(2000, 10, 10))
                .imageUrl("uploads/some_image.png") // Asumsi path setelah upload
                .role(new Role(3, "CASHIER")) // Asumsi Role object
                .build();
        ApiResponse<User> apiResponse = ApiResponse.<User>builder()
                .success(true)
                .message("Cashier registered successfully")
                .data(expectedUser)
                .build();
        when(authService.registerCashier(any(UserRequest.class))).thenReturn(apiResponse);

        ApiResponse<User> response = authController.registerCashier(request);

        assertEquals(apiResponse, response);
        assertTrue(response.isSuccess());
        assertEquals("Cashier registered successfully", response.getMessage());
        assertEquals(expectedUser.getId(), response.getData().getId());
        assertEquals(expectedUser.getName(), response.getData().getName());
        assertEquals(expectedUser.getEmail(), response.getData().getEmail());
        assertEquals(expectedUser.getRole().getRole(), response.getData().getRole().getRole());
        verify(authService, times(1)).registerCashier(any(UserRequest.class));
    }

    @Test
    void changePassword_shouldReturnApiResponseWithString() {
        ChangePasswordUserRequest request = ChangePasswordUserRequest.builder()
                .id_user("1")
                .oldPassword("oldPassword")
                .newPassword("newPassword")
                .confirmNewPassword("newPassword")
                .build();
        ApiResponse<String> apiResponse = ApiResponse.<String>builder()
                .success(true)
                .message("Password changed successfully")
                .data("Password changed successfully")
                .build();
        when(authService.changePassword(request)).thenReturn(apiResponse);

        ApiResponse<String> response = authController.changePassword(request);

        assertEquals(apiResponse, response);
        assertTrue(response.isSuccess());
        assertEquals("Password changed successfully", response.getMessage());
        assertEquals("Password changed successfully", response.getData());
        verify(authService, times(1)).changePassword(request);
    }

    @Test
    void verifyEmail_shouldReturnApiResponseWithSuccessMessage() {
        String email = "test@example.com";
        ApiResponse<String> apiResponse = ApiResponse.<String>builder()
                .success(true)
                .message("Email verified successfully")
                .data("Email verification success")
                .build();
        when(authService.verifyEmail(email)).thenReturn(apiResponse);

        ResponseEntity<ApiResponse<String>> response = authController.verifyEmail(email);

        assertEquals(apiResponse, response.getBody());
        assertTrue(response.getBody().isSuccess());
        assertEquals("Email verified successfully", response.getBody().getMessage());
        verify(authService, times(1)).verifyEmail(email);
    }

    @Test
    void resetPassword_shouldReturnApiResponseWithSuccessMessage() {
        String email = "test@example.com";
        String newPassword = "newPassword";
        String confirmPassword = "newPassword";
        ApiResponse<String> apiResponse = ApiResponse.<String>builder()
                .success(true)
                .message("Password reset successfully")
                .data("Password reset success")
                .build();
        when(authService.resetPassword(email, newPassword, confirmPassword)).thenReturn(apiResponse);

        ResponseEntity<ApiResponse<String>> response = authController.resetPassword(email, newPassword, confirmPassword);

        assertEquals(apiResponse, response.getBody());
        assertTrue(response.getBody().isSuccess());
        assertEquals("Password reset successfully", response.getBody().getMessage());
        verify(authService, times(1)).resetPassword(email, newPassword, confirmPassword);
    }


}