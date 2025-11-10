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
import com.gymmaestro.api.security.SecurityConfiguration;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.security.core.context.SecurityContextHolder;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final JwtProvider jwtProvider;
    private final AuthenticationManager authenticationManager;
    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public ApiResponse<AuthResponse> login(AuthRequest request) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
            );
        } catch (AuthenticationException e) {
            return new ApiResponse<>(false, "Incorrect email or password", null);
        }

        Optional<User> userOptional = userRepository.findByEmail(request.getEmail());
        if (userOptional.isEmpty()) {
            return new ApiResponse<>(false, "User not found", null);
        }

        User user = userOptional.get();
        String accessToken = jwtProvider.generateTokenWithRole(user.getEmail(), user.getRole().getRole());
        String refreshToken = jwtProvider.generateRefreshToken(user.getEmail());

        AuthResponse authResponse = new AuthResponse(accessToken, refreshToken, user.getId(), user.getName(), user.getEmail(), user.getRole().getRole());
        return new ApiResponse<>(true, "Login successful", authResponse);
    }

    public ApiResponse<User> registerAdmin(UserRequest request) {
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            return new ApiResponse<>(false, "Email is already in use", null);
        }
        Optional<Role> userRole = roleRepository.findByRole("ADMIN");
        if (userRole.isEmpty()) {
            return new ApiResponse<>(false, "Role not found", null);
        }

        if (!request.getPassword().equals(request.getConfirmPassword())) {
            return new ApiResponse<>(false, "New password and confirmation do not match", null);
        }

        User newUser = new User();
        newUser.setEmail(request.getEmail());
        newUser.setPassword(passwordEncoder.encode(request.getPassword()));
        newUser.setName(request.getName());
        newUser.setAddress(request.getAddress());
        newUser.setBirthDate(request.getBirthDate());
        newUser.setRole(userRole.get());

        String imageUrl = null;
        System.out.println("Image file: " + request.getImageUrl());
        if (request.getImageUrl() != null && !request.getImageUrl().isEmpty()) {
            try {
                String fileName = System.currentTimeMillis() + "_" + request.getImageUrl().getOriginalFilename();
                String uploadDir = System.getProperty("user.dir") + File.separator + "uploads";
                Path uploadPath = Paths.get(uploadDir);

                if (!Files.exists(uploadPath)) {
                    Files.createDirectories(uploadPath);
                }

                Path filePath = uploadPath.resolve(fileName);

                try {
                    System.out.println("File path: " + filePath.toAbsolutePath());
                    request.getImageUrl().transferTo(filePath.toFile());
                    System.out.println("File uploaded successfully.");
                } catch (IOException e) {
                    e.printStackTrace();
                    System.out.println("Gagal upload file: " + e.getMessage());
                }

                imageUrl = "uploads/" + fileName;
            } catch (Exception e) {
                return new ApiResponse<>(false, "Failed to upload image", null);
            }
        }

        newUser.setImageUrl(imageUrl);

        userRepository.saveAndFlush(newUser);
        return new ApiResponse<>(true, "Admin registered successfully", newUser);
    }

    public ApiResponse<User> registerUser(UserRequest request) {
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            return new ApiResponse<>(false, "Email is already in use", null);
        }
        Optional<Role> userRole = roleRepository.findByRole("USER");
        if (userRole.isEmpty()) {
            return new ApiResponse<>(false, "Role not found", null);
        }

        if (!request.getPassword().equals(request.getConfirmPassword())) {
            return new ApiResponse<>(false, "New password and confirmation do not match", null);
        }

        User newUser = new User();
        newUser.setEmail(request.getEmail());
        newUser.setPassword(passwordEncoder.encode(request.getPassword()));
        newUser.setName(request.getName());
        newUser.setAddress(request.getAddress());
        newUser.setBirthDate(request.getBirthDate());
        newUser.setRole(userRole.get());


        String imageUrl = null;
        System.out.println("Image file: " + request.getImageUrl());
        if (request.getImageUrl() != null && !request.getImageUrl().isEmpty()) {
            try {
                String fileName = System.currentTimeMillis() + "_" + request.getImageUrl().getOriginalFilename();
                String uploadDir = System.getProperty("user.dir") + File.separator + "uploads";
                Path uploadPath = Paths.get(uploadDir);

                if (!Files.exists(uploadPath)) {
                    Files.createDirectories(uploadPath);
                }

                Path filePath = uploadPath.resolve(fileName);

                try {
                    System.out.println("File path: " + filePath.toAbsolutePath());
                    request.getImageUrl().transferTo(filePath.toFile());
                    System.out.println("File uploaded successfully.");
                } catch (IOException e) {
                    e.printStackTrace();
                    System.out.println("Gagal upload file: " + e.getMessage());
                }

                imageUrl = "uploads/" + fileName;
            } catch (Exception e) {
                return new ApiResponse<>(false, "Failed to upload image", null);
            }
        }


        newUser.setImageUrl(imageUrl);

        userRepository.saveAndFlush(newUser);
        return new ApiResponse<>(true, "User registered successfully", newUser);
    }

    public ApiResponse<User> registerCashier(UserRequest request) {
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            return new ApiResponse<>(false, "Email is already in use", null);
        }
        Optional<Role> userRole = roleRepository.findByRole("CASHIER");
        if (userRole.isEmpty()) {
            return new ApiResponse<>(false, "Role not found", null);
        }

        if (!request.getPassword().equals(request.getConfirmPassword())) {
            return new ApiResponse<>(false, "New password and confirmation do not match", null);
        }

        User newUser = new User();
        newUser.setEmail(request.getEmail());
        newUser.setPassword(passwordEncoder.encode(request.getPassword()));
        newUser.setName(request.getName());
        newUser.setAddress(request.getAddress());
        newUser.setBirthDate(request.getBirthDate());
        newUser.setRole(userRole.get());

        String imageUrl = null;
        if (request.getImageUrl() != null && !request.getImageUrl().isEmpty()) {
            try {
                String fileName = System.currentTimeMillis() + "_" + request.getImageUrl().getOriginalFilename();
                String uploadDir = System.getProperty("user.dir") + File.separator + "uploads";
                Path uploadPath = Paths.get(uploadDir);

                if (!Files.exists(uploadPath)) {
                    Files.createDirectories(uploadPath);
                }

                Path filePath = uploadPath.resolve(fileName);

                try {
                    System.out.println("File path: " + filePath.toAbsolutePath());
                    request.getImageUrl().transferTo(filePath.toFile());
                    System.out.println("File uploaded successfully.");
                } catch (IOException e) {
                    e.printStackTrace();
                    System.out.println("Gagal upload file: " + e.getMessage());
                }

                imageUrl = "uploads/" + fileName;
            } catch (Exception e) {
                return new ApiResponse<>(false, "Failed to upload image", null);
            }
        }

        newUser.setImageUrl(imageUrl);

        userRepository.saveAndFlush(newUser);
        return new ApiResponse<>(true, "Cashier registered successfully", newUser);
    }

    public ApiResponse<AuthResponse> refreshToken(String refreshToken) {
        String email = jwtProvider.extractEmail(refreshToken);

        if (email != null && jwtProvider.isTokenValid(refreshToken, email)) {
            String newAccessToken = jwtProvider.generateTokenWithRole(email, jwtProvider.extractRole(refreshToken));
            String newRefreshToken = jwtProvider.generateRefreshToken(email);

            User user = userRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("User tidak ditemukan"));

            AuthResponse authResponse = new AuthResponse(newAccessToken, newRefreshToken, user.getId(), user.getName(), email, user.getRole().getRole());
            return new ApiResponse<>(true, "Refresh token successful", authResponse);
        } else {
            return new ApiResponse<>(false, "Invalid refresh token", null);
        }
    }


    public ApiResponse<String> changePassword(ChangePasswordUserRequest request) {
        Optional<User> userOptional = userRepository.findById(request.getId_user());

        if (userOptional.isEmpty()) {
            return new ApiResponse<>(false, "User not found", null);
        }

        User user = userOptional.get();

        if (!passwordEncoder.matches(request.getOldPassword(), user.getPassword())) {
            return new ApiResponse<>(false, "Old password is incorrect : " + user.getName(), null);
        }

        if (!request.getNewPassword().equals(request.getConfirmNewPassword())) {
            return new ApiResponse<>(false, "New password and confirmation do not match", null);
        }

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.saveAndFlush(user);

        return new ApiResponse<>(true, "Password changed successfully", null);
    }

    public ApiResponse<String> verifyEmail(String email) {
        Optional<User> userOptional = userRepository.findByEmail(email);

        if (userOptional.isEmpty()) {
            return new ApiResponse<>(false, "Email not registered", null);
        }

        return new ApiResponse<>(true, "Email Found", null);
    }

    public ApiResponse<String> resetPassword(String email, String newPassword, String confirmPassword) {
        Optional<User> userOptional = userRepository.findByEmail(email);

        if (userOptional.isEmpty()) {
            return new ApiResponse<>(false, "User not found", null);
        }

        if (!newPassword.equals(confirmPassword)) {
            return new ApiResponse<>(false, "New password and confirmation do not match", null);
        }

        User user = userOptional.get();
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.saveAndFlush(user);

        return new ApiResponse<>(true, "Password has been reset successfully", null);
    }



}
