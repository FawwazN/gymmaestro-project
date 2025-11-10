package com.gymmaestro.api.service.impl;

import com.gymmaestro.api.entity.Role;
import com.gymmaestro.api.entity.Trainer;
import com.gymmaestro.api.entity.User;
import com.gymmaestro.api.model.request.CreateTrainerRequest;
import com.gymmaestro.api.model.request.SearchTrainerRequest;
import com.gymmaestro.api.model.request.UpdateTrainerRequest;
import com.gymmaestro.api.model.response.TrainerResponse;
import com.gymmaestro.api.repository.RoleRepository;
import com.gymmaestro.api.repository.TrainerRepository;
import com.gymmaestro.api.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TrainerServiceImplTest {

    @Mock
    private TrainerRepository trainerRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private RoleRepository roleRepository;

    @InjectMocks
    private TrainerServiceImpl trainerService;

    private Trainer trainer;
    private CreateTrainerRequest createRequest;
    private UpdateTrainerRequest updateRequest;
    private Role trainerRole;
    private User user;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        trainerRole = new Role();
        trainerRole.setId(1);
        trainerRole.setRole("TRAINER");

        user = new User();
        user.setId(String.valueOf(1));
        user.setName("John Doe");
        user.setEmail("john.doe@example.com");
        user.setRole(trainerRole);

        trainer = Trainer.builder()
                .id(1)
                .user(user)
                .bio("Experienced trainer")
                .capacity(10)
                .createdAt(new Date())
                .build();

        createRequest = new CreateTrainerRequest();
        createRequest.setName("John Doe");
        createRequest.setEmail("john.doe@example.com");
        createRequest.setPassword("password");
        createRequest.setConfirmPassword("password");
        createRequest.setAddress("Some address");
        LocalDate birthDate = new Date().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        createRequest.setBirthDate(birthDate);
        createRequest.setBio("Experienced trainer");
        createRequest.setCapacity(10);
        createRequest.setImageUrl(mock(MultipartFile.class));

        updateRequest = new UpdateTrainerRequest();
        updateRequest.setId(1);
        updateRequest.setName("Updated Name");
        updateRequest.setEmail("updated.email@example.com");
        updateRequest.setAddress("Updated address");
        updateRequest.setBio("Updated bio");
        updateRequest.setCapacity(15);
        updateRequest.setImageUrl(mock(MultipartFile.class));
    }

    @Test
    void testCreate_success() {
        when(userRepository.existsByEmail(createRequest.getEmail())).thenReturn(false);
        when(roleRepository.findByRole("TRAINER")).thenReturn(Optional.of(trainerRole));
        when(userRepository.saveAndFlush(any(User.class))).thenReturn(user);
        when(trainerRepository.save(any(Trainer.class))).thenReturn(trainer);

        TrainerResponse response = trainerService.create(createRequest);

        assertNotNull(response);
        assertEquals(trainer.getId(), response.getId());
        assertEquals(user.getName(), response.getUser().getName());
        assertEquals(user.getEmail(), response.getUser().getEmail());
    }

    @Test
    void testCreate_emailAlreadyExists() {
        when(userRepository.existsByEmail(createRequest.getEmail())).thenReturn(true);

        assertThrows(RuntimeException.class, () -> trainerService.create(createRequest));
        verify(roleRepository, never()).findByRole(anyString());
        verify(userRepository, never()).saveAndFlush(any());
        verify(trainerRepository, never()).save(any());
    }

    @Test
    void testCreate_roleNotFound() {
        when(userRepository.existsByEmail(createRequest.getEmail())).thenReturn(false);
        when(roleRepository.findByRole("TRAINER")).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> trainerService.create(createRequest));
        verify(userRepository, never()).saveAndFlush(any());
        verify(trainerRepository, never()).save(any());
    }

    @Test
    void testCreate_passwordMismatch() {
        createRequest.setConfirmPassword("wrongpassword");
        when(userRepository.existsByEmail(createRequest.getEmail())).thenReturn(false);
        when(roleRepository.findByRole("TRAINER")).thenReturn(Optional.of(trainerRole));

        assertThrows(RuntimeException.class, () -> trainerService.create(createRequest));
        verify(userRepository, never()).saveAndFlush(any());
        verify(trainerRepository, never()).save(any());
    }

    @Test
    void testGetById_found() {
        when(trainerRepository.findById(1)).thenReturn(Optional.of(trainer));

        TrainerResponse response = trainerService.getById(1);

        assertNotNull(response);
        assertEquals(trainer.getId(), response.getId());
        assertEquals(user.getName(), response.getUser().getName());
    }

    @Test
    void testGetById_notFound() {
        when(trainerRepository.findById(1)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> trainerService.getById(1));
        assertEquals("Trainer not found", assertThrows(RuntimeException.class, () -> trainerService.getById(1)).getMessage());
    }

    @Test
    void testGetAll_empty() {
        SearchTrainerRequest searchRequest = new SearchTrainerRequest();
        when(trainerRepository.findAll(any(Specification.class), any(Pageable.class))).thenReturn(Page.empty());

        Page<TrainerResponse> responsePage = trainerService.getAll(searchRequest);

        assertNotNull(responsePage);
        assertTrue(responsePage.isEmpty());
        verify(trainerRepository, times(1)).findAll(any(Specification.class), any(Pageable.class));
    }

    @Test
    void testGetAll_withData() {
        SearchTrainerRequest searchRequest = new SearchTrainerRequest();
        Page<Trainer> trainerPage = new PageImpl<>(List.of(trainer));
        when(trainerRepository.findAll(any(Specification.class), any(Pageable.class))).thenReturn(trainerPage);

        Page<TrainerResponse> responsePage = trainerService.getAll(searchRequest);

        assertNotNull(responsePage);
        assertEquals(1, responsePage.getTotalElements());
        assertEquals(trainer.getId(), responsePage.getContent().get(0).getId());
        assertEquals(user.getName(), responsePage.getContent().get(0).getUser().getName());
        verify(trainerRepository, times(1)).findAll(any(Specification.class), any(Pageable.class));
    }

    @Test
    void testUpdate_success() {
        when(trainerRepository.findById(updateRequest.getId())).thenReturn(Optional.of(trainer));
        when(userRepository.findByEmail(updateRequest.getEmail())).thenReturn(Optional.empty());
        when(userRepository.saveAndFlush(any(User.class))).thenReturn(user);
        when(trainerRepository.save(any(Trainer.class))).thenReturn(trainer);

        TrainerResponse response = trainerService.update(updateRequest);

        assertNotNull(response);
        assertEquals(updateRequest.getName(), response.getUser().getName());
        assertEquals(updateRequest.getEmail(), response.getUser().getEmail());
        assertEquals(updateRequest.getBio(), response.getBio());
        assertEquals(updateRequest.getCapacity(), response.getCapacity());
        verify(trainerRepository, times(1)).findById(updateRequest.getId());
        verify(userRepository, times(1)).saveAndFlush(any(User.class));
        verify(trainerRepository, times(1)).save(any(Trainer.class));
    }

    @Test
    void testUpdate_trainerNotFound() {
        when(trainerRepository.findById(updateRequest.getId())).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> trainerService.update(updateRequest));
        assertEquals("Trainer not found", assertThrows(RuntimeException.class, () -> trainerService.update(updateRequest)).getMessage());
        verify(userRepository, never()).saveAndFlush(any());
        verify(trainerRepository, never()).save(any());
    }

    @Test
    void testUpdate_emailAlreadyInUse() {
        User existingUserWithEmail = new User();
        existingUserWithEmail.setId("2");
        existingUserWithEmail.setEmail(updateRequest.getEmail());

        when(trainerRepository.findById(updateRequest.getId())).thenReturn(Optional.of(trainer));
        when(userRepository.findByEmail(updateRequest.getEmail())).thenReturn(Optional.of(existingUserWithEmail));

        assertThrows(RuntimeException.class, () -> trainerService.update(updateRequest));
        assertEquals("Email is already in use", assertThrows(RuntimeException.class, () -> trainerService.update(updateRequest)).getMessage());
        verify(userRepository, never()).saveAndFlush(any());
        verify(trainerRepository, never()).save(any());
    }

    @Test
    void testDelete_success() {
        when(trainerRepository.findById(1)).thenReturn(Optional.of(trainer));
        doNothing().when(trainerRepository).delete(trainer);

        assertDoesNotThrow(() -> trainerService.delete(1));
        verify(trainerRepository, times(1)).findById(1);
        verify(trainerRepository, times(1)).delete(trainer);
    }

    @Test
    void testDelete_notFound() {
        when(trainerRepository.findById(1)).thenReturn(Optional.empty());

        RuntimeException thrown = assertThrows(RuntimeException.class, () -> trainerService.delete(1));
        assertEquals("Trainer not found", thrown.getMessage());
        verify(trainerRepository, times(1)).findById(1);
    }
}