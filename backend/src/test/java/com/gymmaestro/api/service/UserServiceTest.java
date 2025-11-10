package com.gymmaestro.api.service;

import com.gymmaestro.api.entity.Member;
import com.gymmaestro.api.entity.Role;
import com.gymmaestro.api.entity.Trainer;
import com.gymmaestro.api.entity.User;
import com.gymmaestro.api.model.request.SearchUserRequest;
import com.gymmaestro.api.model.request.UserRequest;
import com.gymmaestro.api.model.response.ApiResponse;
import com.gymmaestro.api.model.response.UserResponse;
import com.gymmaestro.api.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.ArgumentMatchers;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private TransactionRepository transactionRepository;
    @Mock
    private ReservationRepository reservationRepository;
    @Mock
    private ScheduleRepository scheduleRepository;
    @Mock
    private TrainerRepository trainerRepository;
    @Mock
    private MemberRepository memberRepository;
    @Mock
    private PresenceRepository presenceRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    private User user;
    private UserRequest userRequest;
    private Role role;

    @BeforeEach
    void setUp() {
        role = new Role();
        role.setRole("USER");

        user = User.builder()
                .id("1")
                .name("John Doe")
                .email("john.doe@example.com")
                .password("password")
                .address("123 Main St")
                .birthDate(LocalDate.of(1990, 1, 1))
                .imageUrl("/uploads/image.jpg")
                .role(role)
                .build();

        userRequest = UserRequest.builder()
                .id("1")
                .name("Updated Name")
                .email("updated.email@example.com")
                .password("newpassword")
                .address("456 New St")
                .birthDate(LocalDate.of(2000, 2, 2))
                .imageUrl(mock(MultipartFile.class))
                .build();
    }

    @Test
    void testUpdateUserProfile_userNotFound() {
        when(userRepository.findById("1")).thenReturn(Optional.empty());

        RuntimeException thrown = assertThrows(RuntimeException.class, () -> userService.updateUserProfile(userRequest, "john.doe@example.com"));
        assertEquals("User not found", thrown.getMessage());
        verify(userRepository, never()).saveAndFlush(any(User.class));
    }

    @Test
    void testUpdateUserProfile_emailAlreadyInUse() {
        User existingUser = User.builder().id("2").email("updated.email@example.com").build();
        when(userRepository.findById("1")).thenReturn(Optional.of(user));
        when(userRepository.findByEmail("updated.email@example.com")).thenReturn(Optional.of(existingUser));

        ApiResponse<UserResponse> response = userService.updateUserProfile(userRequest, "john.doe@example.com");

        assertFalse(response.isSuccess());
        assertEquals("Email is already in use", response.getMessage());
        assertNull(response.getData());
        verify(userRepository, never()).saveAndFlush(any(User.class));
    }

    @Test
    void testGetAllUsers_success() {
        SearchUserRequest request = SearchUserRequest.builder().page(1).size(10).sortBy("name").direction("ASC").build();
        Page<User> userPage = new PageImpl<>(List.of(user));
        when(userRepository.findAll(any(Specification.class), any(Pageable.class))).thenReturn(userPage);

        Page<User> result = userService.getAllUsers(request);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals(user, result.getContent().get(0));
        verify(userRepository, times(1)).findAll(any(Specification.class), any(Pageable.class));
    }

    @Test
    void testGetAllUsers_defaultPage() {
        SearchUserRequest request = SearchUserRequest.builder().size(10).sortBy("name").direction("ASC").build();
        Page<User> userPage = new PageImpl<>(List.of(user));
    }

    @Test
    void testGetUserById_success() {
        when(userRepository.findById("1")).thenReturn(Optional.of(user));

        ApiResponse<UserResponse> response = userService.getUserById("1");

        assertTrue(response.isSuccess());
        assertEquals("User found", response.getMessage());
        assertNotNull(response.getData());
        assertEquals(user.getId(), response.getData().getId());
        assertEquals(user.getName(), response.getData().getName());
        verify(userRepository, times(1)).findById("1");
    }

    @Test
    void testGetUserById_notFound() {
        when(userRepository.findById("1")).thenReturn(Optional.empty());

        RuntimeException thrown = assertThrows(RuntimeException.class, () -> userService.getUserById("1"));
        assertEquals("User not found", thrown.getMessage());
        verify(userRepository, times(1)).findById("1");
    }

    @Test
    void testUpdateUserProfile_invalidFileName() throws IOException {
        MultipartFile mockFile = mock(MultipartFile.class);
        when(mockFile.isEmpty()).thenReturn(false);
        when(mockFile.getOriginalFilename()).thenReturn(null);

        userRequest.setImageUrl(mockFile);

        when(userRepository.findById("1")).thenReturn(Optional.of(user));
        when(userRepository.findByEmail("updated.email@example.com")).thenReturn(Optional.empty());

        ApiResponse<UserResponse> response = userService.updateUserProfile(userRequest, "john.doe@example.com");

        assertFalse(response.isSuccess());
        assertEquals("Invalid file name", response.getMessage());
        assertNull(response.getData());
        verify(userRepository, never()).saveAndFlush(any(User.class));
    }

    @Test
    void testUpdateUserProfile_uploadFailed() throws IOException {
        MultipartFile mockFile = mock(MultipartFile.class);
        when(mockFile.isEmpty()).thenReturn(false);
        when(mockFile.getOriginalFilename()).thenReturn("profile.jpg");
        when(mockFile.getInputStream()).thenThrow(new IOException("Simulated IO error"));

        userRequest.setImageUrl(mockFile);

        when(userRepository.findById("1")).thenReturn(Optional.of(user));
        when(userRepository.findByEmail("updated.email@example.com")).thenReturn(Optional.empty());

        ApiResponse<UserResponse> response = userService.updateUserProfile(userRequest, "john.doe@example.com");

        assertFalse(response.isSuccess());
        assertEquals("Failed to upload photo", response.getMessage());
        assertNull(response.getData());
        verify(userRepository, never()).saveAndFlush(any(User.class));
    }

    @Test
    void testDeleteUserById_adminRole() {
        Role adminRole = new Role();
        adminRole.setRole("ADMIN");
        user.setRole(adminRole);

        when(userRepository.findById("1")).thenReturn(Optional.of(user));

        ApiResponse<String> response = userService.deleteUserById("1");

        assertTrue(response.isSuccess());
        assertEquals("User successfully deleted", response.getMessage());
        verify(userRepository, times(1)).delete(user);
    }

    @Test
    void testDeleteUserById_unhandledRole() {
        Role unknownRole = new Role();
        unknownRole.setRole("UNKNOWN");
        user.setRole(unknownRole);

        when(userRepository.findById("1")).thenReturn(Optional.of(user));

        RuntimeException exception = assertThrows(RuntimeException.class, () -> userService.deleteUserById("1"));
        assertEquals("Role not handled: UNKNOWN", exception.getMessage());
        verify(userRepository, never()).delete(any(User.class));
    }

    //---------------------------------------------

    @Test
    void testUpdateUserProfile_invalidImageName() throws IOException {
        MultipartFile multipartFile = mock(MultipartFile.class);
        when(multipartFile.isEmpty()).thenReturn(false);
        when(multipartFile.getOriginalFilename()).thenReturn("");
        userRequest.setImageUrl(multipartFile);

        when(userRepository.findById("1")).thenReturn(Optional.of(user));

        ApiResponse<UserResponse> response = userService.updateUserProfile(userRequest, "email@example.com");

        assertFalse(response.isSuccess());
        assertEquals("Invalid file name", response.getMessage());
    }

    @Test
    void testUpdateUserProfile_failedUpload() throws IOException {
        MultipartFile multipartFile = mock(MultipartFile.class);
        when(multipartFile.isEmpty()).thenReturn(false);
        when(multipartFile.getOriginalFilename()).thenReturn("image.jpg");
        when(multipartFile.getInputStream()).thenThrow(new IOException("Error"));
        userRequest.setImageUrl(multipartFile);

        when(userRepository.findById("1")).thenReturn(Optional.of(user));

        ApiResponse<UserResponse> response = userService.updateUserProfile(userRequest, "email@example.com");

        assertFalse(response.isSuccess());
        assertEquals("Failed to upload photo", response.getMessage());
    }

    @Test
    void testUpdateUserProfile_success() throws IOException {
        MultipartFile multipartFile = mock(MultipartFile.class);
        when(multipartFile.isEmpty()).thenReturn(false);
        when(multipartFile.getOriginalFilename()).thenReturn("image.jpg");
        when(multipartFile.getInputStream()).thenReturn(mock(InputStream.class));
        userRequest.setImageUrl(multipartFile);

        when(userRepository.findById("1")).thenReturn(Optional.of(user));
        when(userRepository.findByEmail("updated.email@example.com")).thenReturn(Optional.empty());

        ApiResponse<UserResponse> response = userService.updateUserProfile(userRequest, "email@example.com");

        assertTrue(response.isSuccess());
        assertEquals("Profile successfully updated", response.getMessage());
    }


    @Test
    void testGetUserById_userNotFound() {
        when(userRepository.findById("1")).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class, () -> userService.getUserById("1"));
        assertEquals("User not found", exception.getMessage());
    }

    @Test
    void testDeleteUserById_success_userRole() {
        role.setRole("USER");
        when(userRepository.findById("1")).thenReturn(Optional.of(user));
        when(reservationRepository.findByUser(user)).thenReturn(List.of());

        ApiResponse<String> response = userService.deleteUserById("1");

        assertTrue(response.isSuccess());
        assertEquals("User successfully deleted", response.getMessage());
    }

    @Test
    void testDeleteUserById_success_trainerRole() {
        role.setRole("TRAINER");
        when(userRepository.findById("1")).thenReturn(Optional.of(user));
        when(trainerRepository.findByUser(user)).thenReturn(new Trainer());

        ApiResponse<String> response = userService.deleteUserById("1");

        assertTrue(response.isSuccess());
    }

    @Test
    void testDeleteUserById_success_memberRole() {
        role.setRole("MEMBER");
        when(userRepository.findById("1")).thenReturn(Optional.of(user));
        when(memberRepository.findByUser(user)).thenReturn(new Member());

        ApiResponse<String> response = userService.deleteUserById("1");

        assertTrue(response.isSuccess());
    }

    @Test
    void testDeleteUserById_success_cashierRole() {
        role.setRole("CASHIER");
        when(userRepository.findById("1")).thenReturn(Optional.of(user));
        when(transactionRepository.findByUser(user)).thenReturn(List.of());

        ApiResponse<String> response = userService.deleteUserById("1");

        assertTrue(response.isSuccess());
    }


    @Test
    void testDeleteUserById_userNotFound() {
        when(userRepository.findById("1")).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class, () -> userService.deleteUserById("1"));
        assertEquals("User not found", exception.getMessage());
    }

}
