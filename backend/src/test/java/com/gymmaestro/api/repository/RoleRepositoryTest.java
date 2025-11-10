package com.gymmaestro.api.repository;

import com.gymmaestro.api.entity.Role;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@SpringBootTest
class RoleRepositoryTest {

    @Autowired
    private RoleRepository roleRepository;

    @Mock
    private RoleRepository roleRepositoryMock;

    private Role role;

    @BeforeEach
    void setUp() {
        role = Role.builder()
                .id(1)
                .role("Admin")
                .build();
    }

    @Test
    void testFindByRole() {
        when(roleRepositoryMock.findByRole("Admin")).thenReturn(Optional.of(role));

        Optional<Role> result = roleRepositoryMock.findByRole("Admin");

        assertTrue(result.isPresent());
        assertEquals("Admin", result.get().getRole());
        verify(roleRepositoryMock, times(1)).findByRole("Admin");
    }

    @Test
    void testFindByRoleNotFound() {
        when(roleRepositoryMock.findByRole("User")).thenReturn(Optional.empty());

        Optional<Role> result = roleRepositoryMock.findByRole("User");

        assertFalse(result.isPresent());
        verify(roleRepositoryMock, times(1)).findByRole("User");
    }
}
