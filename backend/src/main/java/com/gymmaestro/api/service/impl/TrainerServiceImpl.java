package com.gymmaestro.api.service.impl;


import com.gymmaestro.api.entity.Role;
import com.gymmaestro.api.entity.Trainer;
import com.gymmaestro.api.entity.User;
import com.gymmaestro.api.model.request.CreateTrainerRequest;
import com.gymmaestro.api.model.request.SearchTrainerRequest;
import com.gymmaestro.api.model.request.UpdateTrainerRequest;
import com.gymmaestro.api.model.response.ApiResponse;
import com.gymmaestro.api.model.response.TrainerResponse;
import com.gymmaestro.api.model.response.UserResponse;
import com.gymmaestro.api.repository.RoleRepository;
import com.gymmaestro.api.repository.TrainerRepository;
import com.gymmaestro.api.repository.UserRepository;
import com.gymmaestro.api.service.TrainerService;
import com.gymmaestro.api.spesification.TrainerSpecification;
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

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TrainerServiceImpl implements TrainerService {
    private final TrainerRepository trainerRepository;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Override
    public TrainerResponse create(CreateTrainerRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already exists");
        }

        Role trainerRole = roleRepository.findByRole("TRAINER")
                .orElseThrow(() -> new RuntimeException("Role TRAINER not found"));

        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new RuntimeException("New password and confirmation do not match");
        }

        String imageUrl = uploadImage(request.getImageUrl());

        User user = new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setAddress(request.getAddress());
        user.setBirthDate(request.getBirthDate());
        user.setImageUrl(imageUrl);
        user.setRole(trainerRole);
        user = userRepository.saveAndFlush(user);

        Trainer trainer = Trainer.builder()
                .user(user)
                .bio(request.getBio())
                .capacity(request.getCapacity())
                .createdAt(new Date())
                .build();

        trainer = trainerRepository.save(trainer);

        return mapToTrainerResponse(trainer);
    }

    @Override
    public Page<TrainerResponse> getAll(SearchTrainerRequest request) {
        if (request.getPage() == null || request.getPage() <= 0) request.setPage(1);
        if (request.getSize() == null || request.getSize() <= 0) request.setSize(10);
        if (request.getSortBy() == null) request.setSortBy("createdAt");
        if (request.getDirection() == null) request.setDirection("DESC");

        Sort sort = Sort.by(Sort.Direction.fromString(request.getDirection()), request.getSortBy());
        Pageable pageable = PageRequest.of(request.getPage() - 1, request.getSize(), sort);

        Specification<Trainer> spec = TrainerSpecification.getSpecification(request);

        return trainerRepository.findAll(spec, pageable).map(this::mapToTrainerResponse);
    }

    @Override
    public TrainerResponse getById(Integer id) {
        Trainer trainer = trainerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Trainer not found"));

        return mapToTrainerResponse(trainer);
    }

    @Override
    public TrainerResponse update(UpdateTrainerRequest request) {
        Trainer trainer = trainerRepository.findById(request.getId())
                .orElseThrow(() -> new RuntimeException("Trainer not found"));

        User user = trainer.getUser();

        if (request.getEmail() != null && !request.getEmail().isBlank()) {
            if (!request.getEmail().equals(user.getEmail())) {
                if (userRepository.findByEmail(request.getEmail()).isPresent()) {
                    throw  new RuntimeException("Email is already in use");
                }
                user.setEmail(request.getEmail());
            }
        }

        user.setName(request.getName());
        user.setBirthDate(request.getBirthDate());
        user.setAddress(request.getAddress());

        MultipartFile newImage = request.getImageUrl();
        if (newImage != null && !newImage.isEmpty()) {
            String newImageUrl = uploadImage(newImage);
            user.setImageUrl(newImageUrl);
        }

        userRepository.saveAndFlush(user);

        trainer.setBio(request.getBio());
        trainer.setCapacity(request.getCapacity());

        trainer = trainerRepository.save(trainer);

        return mapToTrainerResponse(trainer);
    }


    @Override
    public void delete(Integer id) {
        Trainer trainer = trainerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Trainer not found"));

        trainerRepository.delete(trainer);
    }

    private TrainerResponse mapToTrainerResponse(Trainer trainer) {
        User user = trainer.getUser();
        UserResponse userResponse = new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getAddress(),
                user.getBirthDate(),
                user.getImageUrl(),
                user.getRole().getRole()
        );

        return TrainerResponse.builder()
                .id(trainer.getId())
                .user(userResponse)
                .bio(trainer.getBio())
                .capacity(trainer.getCapacity())
                .createdAt(trainer.getCreatedAt())
                .build();
    }

    private String uploadImage(MultipartFile imageFile) {
        if (imageFile == null || imageFile.isEmpty()) return null;

        try {
            String fileName = System.currentTimeMillis() + "_" + imageFile.getOriginalFilename();
            String uploadDir = System.getProperty("user.dir") + File.separator + "uploads";
            Path uploadPath = Paths.get(uploadDir);

            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            Path filePath = uploadPath.resolve(fileName);
            imageFile.transferTo(filePath.toFile());

            return "uploads/" + fileName;
        } catch (IOException e) {
            throw new RuntimeException("Failed to upload image", e);
        }
    }

    @Override
    public TrainerResponse getByUserId(String userId) {
        Trainer trainer = trainerRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Trainer not found with userId: " + userId));
        return mapToTrainerResponse(trainer);
    }


}
