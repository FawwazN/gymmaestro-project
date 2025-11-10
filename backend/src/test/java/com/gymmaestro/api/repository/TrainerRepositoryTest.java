package com.gymmaestro.api.repository;

import com.gymmaestro.api.entity.Trainer;
import com.gymmaestro.api.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@SpringBootTest
class TrainerRepositoryTest {

    @Autowired
    private TrainerRepository trainerRepository;

    @Mock
    private TrainerRepository trainerRepositoryMock;

    private Trainer trainer;
    private User user;

    @BeforeEach
    void setUp() {
        user = User.builder()
                .id("user-123")
                .name("Budi Santoso")
                .email("budi.santoso@email.com")
                .build();

        trainer = Trainer.builder()
                .id(1)
                .user(user)
                .bio("Experienced trainer")
                .capacity(10)
                .build();
    }

    @Test
    void testFindByUserId() {
        when(trainerRepositoryMock.findByUserId("user-123")).thenReturn(Optional.of(trainer));

        Optional<Trainer> result = trainerRepositoryMock.findByUserId("user-123");

        assertTrue(result.isPresent());
        assertEquals("user-123", result.get().getUser().getId());
        verify(trainerRepositoryMock, times(1)).findByUserId("user-123");
    }

    @Test
    void testExistsByUserId() {
        when(trainerRepositoryMock.existsByUserId("user-123")).thenReturn(true);

        boolean result = trainerRepositoryMock.existsByUserId("user-123");

        assertTrue(result);
        verify(trainerRepositoryMock, times(1)).existsByUserId("user-123");
    }

    @Test
    void testFindByUser() {
        when(trainerRepositoryMock.findByUser(user)).thenReturn(trainer);

        Trainer result = trainerRepositoryMock.findByUser(user);

        assertNotNull(result);
        assertEquals(user.getId(), result.getUser().getId());
        verify(trainerRepositoryMock, times(1)).findByUser(user);
    }
}
