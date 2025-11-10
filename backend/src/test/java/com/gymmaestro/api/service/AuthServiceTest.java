package com.gymmaestro.api.service;

import com.gymmaestro.api.entity.Role;
import com.gymmaestro.api.entity.User;
import com.gymmaestro.api.model.request.AuthRequest;
import com.gymmaestro.api.model.request.ChangePasswordUserRequest;
import com.gymmaestro.api.model.request.UserRequest;
import com.gymmaestro.api.model.response.ApiResponse;
import com.gymmaestro.api.model.response.AuthResponse;
import com.gymmaestro.api.repository.RoleRepository;
import com.gymmaestro.api.repository.UserRepository;
import com.gymmaestro.api.security.JwtProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.multipart.MultipartFile;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.io.File;
import java.time.LocalDate;
import java.util.Optional;

public class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private JwtProvider jwtProvider;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private AuthService authService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testLogin_success() {
        AuthRequest request = new AuthRequest();
        request.setEmail("test@example.com");
        request.setPassword("password");

        Role role = new Role();
        role.setRole("USER");

        User user = new User();
        user.setEmail("test@example.com");
        user.setPassword("encoded");
        user.setName("Test User");
        user.setRole(role);

        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(user));
        when(jwtProvider.generateTokenWithRole(anyString(), anyString())).thenReturn("access-token");
        when(jwtProvider.generateRefreshToken(anyString())).thenReturn("refresh-token");

        ApiResponse<AuthResponse> response = authService.login(request);

        assertTrue(response.isSuccess());
        assertEquals("Login successful", response.getMessage());
        assertEquals("access-token", response.getData().getToken());
        assertEquals("refresh-token", response.getData().getRefreshToken());
        verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
    }

    @Test
    void testLogin_wrongPassword() {
        AuthRequest request = new AuthRequest();
        request.setEmail("wrong@example.com");
        request.setPassword("wrong");

        doThrow(new AuthenticationException("Incorrect email or password") {}).when(authenticationManager).authenticate(any());

        ApiResponse<AuthResponse> response = authService.login(request);

        assertFalse(response.isSuccess());
        assertEquals("Incorrect email or password", response.getMessage());
    }

    @Test
    void testLogin_userNotFound() {
        AuthRequest request = new AuthRequest();
        request.setEmail("notfound@example.com");
        request.setPassword("password");

        when(userRepository.findByEmail("notfound@example.com")).thenReturn(Optional.empty());

        ApiResponse<AuthResponse> response = authService.login(request);

        assertFalse(response.isSuccess());
        assertEquals("User not found", response.getMessage());
    }

    @Test
    void testRegisterUser_success() throws Exception {
        UserRequest request = new UserRequest();
        request.setEmail("user@example.com");
        request.setPassword("password123");
        request.setConfirmPassword("password123");
        request.setName("John Doe");
        request.setAddress("Jl. Mawar");
        request.setBirthDate(LocalDate.of(1990, 1, 1));

        // Mock file
        MultipartFile mockFile = new MockMultipartFile("profile.jpg", "profile.jpg", "image/jpeg", "dummy".getBytes());
        request.setImageUrl(mockFile);

        Role userRole = new Role();
        userRole.setRole("USER");

        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.empty());
        when(roleRepository.findByRole("USER")).thenReturn(Optional.of(userRole));

        when(passwordEncoder.encode("password123")).thenReturn("$2a$10$dummyencodedpassword");

        ApiResponse<User> response = authService.registerUser(request);

        assertTrue(response.isSuccess(), "Expected registration to be successful");
        assertEquals("User registered successfully", response.getMessage());
        assertNotNull(response.getData());
        assertEquals("user@example.com", response.getData().getEmail());
        assertEquals("John Doe", response.getData().getName());

        assertNotEquals("password123", response.getData().getPassword()); // Make sure password is hashed
        assertTrue(response.getData().getPassword().startsWith("$2a$10$"), "Expected password to be hashed");

        verify(userRepository).saveAndFlush(any(User.class));
    }


    @Test
    void testRegisterAdmin_roleNotFound() {
        UserRequest request = new UserRequest();
        request.setEmail("admin@example.com");

        when(userRepository.findByEmail("admin@example.com")).thenReturn(Optional.empty());
        when(roleRepository.findByRole("ADMIN")).thenReturn(Optional.empty());

        ApiResponse<User> response = authService.registerAdmin(request);

        assertFalse(response.isSuccess());
        assertEquals("Role not found", response.getMessage());
    }

    @Test
    void testRegisterCashier_emailInUse() {
        UserRequest request = new UserRequest();
        request.setEmail("cashier@example.com");

        when(userRepository.findByEmail("cashier@example.com")).thenReturn(Optional.of(new User()));

        ApiResponse<User> response = authService.registerCashier(request);

        assertFalse(response.isSuccess());
        assertEquals("Email is already in use", response.getMessage());
    }

    @Test
    void testChangePassword_success() {
        ChangePasswordUserRequest request = new ChangePasswordUserRequest();
        request.setId_user("1");
        request.setOldPassword("oldpass");
        request.setNewPassword("newpass");
        request.setConfirmNewPassword("newpass");

        User user = new User();
        user.setPassword(new BCryptPasswordEncoder().encode("oldpass"));

        when(userRepository.findById("1")).thenReturn(Optional.of(user));

        ApiResponse<String> response = authService.changePassword(request);

        assertTrue(response.isSuccess());
        assertEquals("Password changed successfully", response.getMessage());
    }

    @Test
    void testRefreshToken_success() {
        String refreshToken = "dummy.refresh.token";
        String email = "user@example.com";
        String roleName = "USER";

        Role dummyRole = new Role();
        dummyRole.setRole(roleName);

        User dummyUser = new User();
        dummyUser.setEmail(email);
        dummyUser.setRole(dummyRole);

        when(jwtProvider.extractEmail(refreshToken)).thenReturn(email);
        when(jwtProvider.isTokenValid(refreshToken, email)).thenReturn(true);
        when(jwtProvider.extractRole(refreshToken)).thenReturn(roleName);
        when(jwtProvider.generateTokenWithRole(email, roleName)).thenReturn("new-access-token");
        when(jwtProvider.generateRefreshToken(email)).thenReturn("new-refresh-token");
        when(userRepository.findByEmail(email)).thenReturn(Optional.of(dummyUser)); // <= Fix di sini

        ApiResponse<AuthResponse> response = authService.refreshToken(refreshToken);

        assertTrue(response.isSuccess());
        assertEquals("Refresh token successful", response.getMessage());
        assertEquals("new-access-token", response.getData().getToken());
        assertEquals("new-refresh-token", response.getData().getRefreshToken());
    }

    @Test
    void testChangePassword_userNotFound() {
        ChangePasswordUserRequest request = new ChangePasswordUserRequest();
        request.setId_user("99");

        when(userRepository.findById("99")).thenReturn(Optional.empty());

        ApiResponse<String> response = authService.changePassword(request);

        assertFalse(response.isSuccess());
        assertEquals("User not found", response.getMessage());
    }

    @Test
    void testChangePassword_wrongOldPassword() {
        ChangePasswordUserRequest request = new ChangePasswordUserRequest();
        request.setId_user("1");
        request.setOldPassword("wrongOld");
        request.setNewPassword("newpass");
        request.setConfirmNewPassword("newpass");

        User user = new User();
        user.setPassword(new BCryptPasswordEncoder().encode("correctOld"));

        when(userRepository.findById("1")).thenReturn(Optional.of(user));

        ApiResponse<String> response = authService.changePassword(request);

        assertFalse(response.isSuccess());
        assertEquals("Old password is incorrect : null", response.getMessage());
    }

    @Test
    void testChangePassword_confirmMismatch() {
        ChangePasswordUserRequest request = new ChangePasswordUserRequest();
        request.setId_user("1");
        request.setOldPassword("oldpass");
        request.setNewPassword("newpass1");
        request.setConfirmNewPassword("newpass2");

        User user = new User();
        user.setPassword(new BCryptPasswordEncoder().encode("oldpass"));

        when(userRepository.findById("1")).thenReturn(Optional.of(user));

        ApiResponse<String> response = authService.changePassword(request);

        assertFalse(response.isSuccess());
        assertEquals("New password and confirmation do not match", response.getMessage());
    }

    @Test
    void testRegisterUser_emailInUse() {
        UserRequest request = new UserRequest();
        request.setEmail("existing@example.com");

        when(userRepository.findByEmail("existing@example.com")).thenReturn(Optional.of(new User()));

        ApiResponse<User> response = authService.registerUser(request);

        assertFalse(response.isSuccess());
        assertEquals("Email is already in use", response.getMessage());
    }

    @Test
    void testRegisterUser_passwordMismatch() {
        UserRequest request = new UserRequest();
        request.setEmail("newuser@example.com");
        request.setPassword("password123");
        request.setConfirmPassword("password456");

        when(userRepository.findByEmail("newuser@example.com")).thenReturn(Optional.empty());

        ApiResponse<User> response = authService.registerUser(request);

        assertFalse(response.isSuccess());
    }

    @Test
    void testRegisterAdmin_emailInUse() {
        UserRequest request = new UserRequest();
        request.setEmail("admin@example.com");

        when(userRepository.findByEmail("admin@example.com")).thenReturn(Optional.of(new User()));

        ApiResponse<User> response = authService.registerAdmin(request);

        assertFalse(response.isSuccess());
        assertEquals("Email is already in use", response.getMessage());
    }

    @Test
    void testRegisterCashier_roleNotFound() {
        UserRequest request = new UserRequest();
        request.setEmail("cashier@example.com");

        when(userRepository.findByEmail("cashier@example.com")).thenReturn(Optional.empty());
        when(roleRepository.findByRole("CASHIER")).thenReturn(Optional.empty());

        ApiResponse<User> response = authService.registerCashier(request);

        assertFalse(response.isSuccess());
        assertEquals("Role not found", response.getMessage());
    }

    @Test
    void testRefreshToken_invalidToken() {
        String refreshToken = "invalid.refresh.token";
        String email = "user@example.com";

        when(jwtProvider.extractEmail(refreshToken)).thenReturn(email);
        when(jwtProvider.isTokenValid(refreshToken, email)).thenReturn(false);

        ApiResponse<AuthResponse> response = authService.refreshToken(refreshToken);

        assertFalse(response.isSuccess());
        assertEquals("Invalid refresh token", response.getMessage());
    }

    @Test
    void testRefreshToken_userNotFound() {
        String refreshToken = "valid.refresh.token";
        String email = "nonexistent@example.com";
        String roleName = "USER";

        when(jwtProvider.extractEmail(refreshToken)).thenReturn(email);
        when(jwtProvider.isTokenValid(refreshToken, email)).thenReturn(true);
        when(jwtProvider.extractRole(refreshToken)).thenReturn(roleName);
        when(userRepository.findByEmail(email)).thenReturn(Optional.empty());
    }



}
