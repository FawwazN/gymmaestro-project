package com.gymmaestro.api.controller;

import com.gymmaestro.api.entity.User;
import com.gymmaestro.api.model.request.SearchUserRequest;
import com.gymmaestro.api.model.request.UserRequest;
import com.gymmaestro.api.model.response.*;
import com.gymmaestro.api.service.UserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserControllerTest {

    @Mock
    private UserService userService;

    @InjectMocks
    private UserController userController;

    @Mock
    private UserDetails userDetails;

    @Test
    void updateProfile_shouldReturnOkAndApiResponseWithUserResponse() {
        MultipartFile mockImage = new MockMultipartFile("image", "image.png", "image/png", "some image".getBytes());
        UserRequest request = UserRequest.builder()
                .name("Updated Name")
                .email("test@example.com")
                .password("newPassword")
                .confirmPassword("newPassword")
                .address("Updated Address")
                .birthDate(LocalDate.of(2000, 5, 10))
                .imageUrl(mockImage)
                .build();
        String email = "test@example.com";
        when(userDetails.getUsername()).thenReturn(email);

        UserResponse expectedResponse = UserResponse.builder()
                .id("1")
                .name("Updated Name")
                .email("test@example.com")
                .address("Updated Address")
                .birthDate(LocalDate.of(2000, 5, 10))
                .imageUrl("/images/default.png")
                .role("MEMBER")
                .build();
        ApiResponse<UserResponse> apiResponse = ApiResponse.<UserResponse>builder()
                .success(true)
                .message("User profile updated successfully")
                .data(expectedResponse)
                .build();
        when(userService.updateUserProfile(request, email)).thenReturn(apiResponse);

        ApiResponse<UserResponse> response = userController.updateProfile(request, userDetails);

        assertEquals(apiResponse, response);
        assertTrue(response.isSuccess());
        assertEquals("User profile updated successfully", response.getMessage());
        assertEquals(expectedResponse, response.getData());
        verify(userService, times(1)).updateUserProfile(request, email);
    }

    @Test
    void getAllUsers_shouldReturnOkAndCommonResponseWithUsers() {
        User user = User.builder()
                .id("1")
                .name("John Doe")
                .email("john@example.com")
                .address("123 Main St")
                .birthDate(LocalDate.of(1990, 1, 1))
                .build();

        Page<User> userPage = new PageImpl<>(List.of(user));
        when(userService.getAllUsers(any(SearchUserRequest.class))).thenReturn(userPage);

        ResponseEntity<CommonResponse<List<User>>> responseEntity = userController.getAllUsers(
                1, 10, "name", "asc", null, null, null, null, null);

        assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
        assertNotNull(responseEntity.getBody());
        assertEquals(1, responseEntity.getBody().getData().size());
        assertEquals("Success Get All Users", responseEntity.getBody().getMessage());
        verify(userService, times(1)).getAllUsers(any(SearchUserRequest.class));
    }

    @Test
    void getUserById_shouldReturnOkAndApiResponseWithUserResponse() {
        String userId = "1";
        UserResponse expectedResponse = UserResponse.builder()
                .id(userId)
                .name("John Doe")
                .email("john.doe@example.com")
                .address("123 Main St")
                .birthDate(LocalDate.of(1990, 1, 15))
                .imageUrl("/images/default.png")
                .role("MEMBER")
                .build();
        ApiResponse<UserResponse> apiResponse = ApiResponse.<UserResponse>builder()
                .success(true)
                .message("User data retrieved successfully")
                .data(expectedResponse)
                .build();
        when(userService.getUserById(userId)).thenReturn(apiResponse);

        ResponseEntity<ApiResponse<UserResponse>> responseEntity = userController.getUserById(userId);
        ApiResponse<UserResponse> response = responseEntity.getBody();

        assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
        assertNotNull(response);
        assertTrue(response.isSuccess());
        assertEquals("User data retrieved successfully", response.getMessage());
        assertEquals(expectedResponse, response.getData());
        verify(userService, times(1)).getUserById(userId);
    }

    @Test
    void deleteUser_shouldReturnOkAndApiResponseWithString() {
        String userId = "1";
        ApiResponse<String> apiResponse = ApiResponse.<String>builder()
                .success(true)
                .message("User deleted successfully")
                .data("User deleted successfully")
                .build();
        when(userService.deleteUserById(userId)).thenReturn(apiResponse);

        ResponseEntity<ApiResponse<String>> responseEntity = userController.deleteUser(userId);
        ApiResponse<String> response = responseEntity.getBody();

        assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
        assertNotNull(response);
        assertTrue(response.isSuccess());
        assertEquals("User deleted successfully", response.getMessage());
        assertEquals("User deleted successfully", response.getData());
        verify(userService, times(1)).deleteUserById(userId);
    }
}
