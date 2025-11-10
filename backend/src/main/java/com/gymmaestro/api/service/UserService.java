package com.gymmaestro.api.service;

import com.gymmaestro.api.entity.Member;
import com.gymmaestro.api.entity.Reservation;
import com.gymmaestro.api.entity.Trainer;
import com.gymmaestro.api.entity.User;
import com.gymmaestro.api.model.request.SearchUserRequest;
import com.gymmaestro.api.model.request.UserRequest;
import com.gymmaestro.api.model.response.ApiResponse;
import com.gymmaestro.api.model.response.MemberResponse;
import com.gymmaestro.api.model.response.UserResponse;
import com.gymmaestro.api.repository.*;
import com.gymmaestro.api.spesification.UserSpecification;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    private final TransactionRepository transactionRepository;
    private final ReservationRepository reservationRepository;
    private final ScheduleRepository scheduleRepository;
    private final TrainerRepository trainerRepository;
    private final MemberRepository memberRepository;
    private final PresenceRepository presenceRepository;

    public ApiResponse<UserResponse> updateUserProfile(UserRequest request, String email) {
        User user = userRepository.findById(request.getId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (request.getName() != null && !request.getName().isBlank()) {
            user.setName(request.getName());
        }

        if (request.getEmail() != null && !request.getEmail().isBlank()) {
            if (!request.getEmail().equals(user.getEmail())) {
                if (userRepository.findByEmail(request.getEmail()).isPresent()) {
                    return new ApiResponse<>(false, "Email is already in use", null);
                }
                user.setEmail(request.getEmail());
            }
        }

        if (request.getAddress() != null && !request.getAddress().isBlank()) {
            user.setAddress(request.getAddress());
        }

        if (request.getBirthDate() != null) {
            user.setBirthDate(request.getBirthDate());
        }

        if (request.getPassword() != null && !request.getPassword().isBlank()) {
            user.setPassword(passwordEncoder.encode(request.getPassword()));
        }

        MultipartFile imageFile = request.getImageUrl();
        if (imageFile != null && !imageFile.isEmpty()) {
            try {
                Path uploadDir = Paths.get("uploads");
                Files.createDirectories(uploadDir);

                String originalFileName = imageFile.getOriginalFilename();
                if (originalFileName == null || originalFileName.isBlank()) {
                    return new ApiResponse<>(false, "Invalid file name", null);
                }

                String fileName = UUID.randomUUID() + "_" + originalFileName;
                Path filePath = uploadDir.resolve(fileName);

                Files.copy(imageFile.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

                user.setImageUrl("/uploads/" + fileName);
            } catch (IOException e) {
                return new ApiResponse<>(false, "Failed to upload photo", null);
            }
        }

        userRepository.saveAndFlush(user);

        UserResponse userResponse = new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getAddress(),
                user.getBirthDate(),
                user.getImageUrl(),
                user.getRole().getRole()
        );

        return new ApiResponse<>(true, "Profile successfully updated", userResponse);
    }


    public Page<User> getAllUsers(SearchUserRequest request) {
        if(request.getPage() <= 0) request.setPage(1);

        Sort sort = Sort.by(Sort.Direction.fromString(request.getDirection()), request.getSortBy());
        Pageable pageable = PageRequest.of(request.getPage() - 1, request.getSize(), sort);

        Specification<User> specification = UserSpecification.getSpecification(request);
        return userRepository.findAll(specification, pageable);
    }

    public ApiResponse<UserResponse> getUserById(String id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));

        UserResponse userResponse = new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getAddress(),
                user.getBirthDate(),
                user.getImageUrl(),
                user.getRole().getRole()
        );

        return new ApiResponse<>(true, "User found", userResponse);
    }

    @Transactional
    public ApiResponse<String> deleteUserById(String id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));

        String roleName = user.getRole().getRole();

        switch (roleName) {
            case "ADMIN":

                break;

            case "USER":
                List<Reservation> reservations = reservationRepository.findByUser(user);
                for (Reservation r : reservations) {
                    transactionRepository.findByReservation(r).forEach(tx -> tx.setReservation(null));
                    transactionRepository.saveAll(transactionRepository.findByReservation(r));
                }
                reservationRepository.deleteAll(reservations);
                break;

            case "TRAINER":
                Trainer trainer = trainerRepository.findByUser(user);
                if (trainer != null) {
                    scheduleRepository.deleteByTrainer(trainer);
                    trainerRepository.delete(trainer);
                }
                break;

            case "MEMBER":
                Member member = memberRepository.findByUser(user);
                if (member != null) {
                    scheduleRepository.deleteByMember(member);
                    presenceRepository.deleteByMember(member);

                    transactionRepository.findByMember(member).forEach(tx -> tx.setMember(null));
                    transactionRepository.saveAll(transactionRepository.findByMember(member));

                    memberRepository.delete(member);
                }
                break;

            case "CASHIER":
                transactionRepository.findByUser(user).forEach(tx -> tx.setUser(null));
                transactionRepository.saveAll(transactionRepository.findByUser(user));
                break;

            default:
                throw new RuntimeException("Role not handled: " + roleName);
        }

        userRepository.delete(user);
        return new ApiResponse<>(true, "User successfully deleted", null);
    }
}
