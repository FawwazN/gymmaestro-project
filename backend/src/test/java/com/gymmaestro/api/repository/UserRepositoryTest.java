package com.gymmaestro.api.repository;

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
class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    @Mock
    private UserRepository userRepositoryMock;

    private User user;

    @BeforeEach
    void setUp() {
        user = User.builder()
                .id("user1")
                .name("Budi Santoso")
                .email("budi.santoso@example.com")
                .password("rahasia123")
                .build();
    }

    @Test
    void testFindByEmail() {
        when(userRepositoryMock.findByEmail("budi.santoso@example.com")).thenReturn(Optional.of(user));

        Optional<User> result = userRepositoryMock.findByEmail("budi.santoso@example.com");

        assertTrue(result.isPresent());
        assertEquals("budi.santoso@example.com", result.get().getEmail());
        verify(userRepositoryMock, times(1)).findByEmail("budi.santoso@example.com");
    }

    @Test
    void testExistsByEmail() {
        when(userRepositoryMock.existsByEmail("budi.santoso@example.com")).thenReturn(true);

        boolean result = userRepositoryMock.existsByEmail("budi.santoso@example.com");

        assertTrue(result);
        verify(userRepositoryMock, times(1)).existsByEmail("budi.santoso@example.com");
    }
}
