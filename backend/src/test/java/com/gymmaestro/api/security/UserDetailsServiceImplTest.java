package com.gymmaestro.api.security;

import com.gymmaestro.api.entity.Role;
import com.gymmaestro.api.entity.User;
import com.gymmaestro.api.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class UserDetailsServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserDetailsServiceImpl userDetailsService;

    @Test
    void testLoadUserByUsernameBerhasil() {
        Role role = new Role();
        role.setRole("USER");
        User user = new User("1", role, "Ayu", "ayu@mail.com", "rahasia", null, "Jakarta", null);
        when(userRepository.findByEmail("ayu@mail.com")).thenReturn(Optional.of(user));

        UserDetailsImpl result = (UserDetailsImpl) userDetailsService.loadUserByUsername("ayu@mail.com");

        assertEquals("ayu@mail.com", result.getUsername());
        assertEquals("rahasia", result.getPassword());
    }

    @Test
    void testLoadUserByUsernameGagal() {
        when(userRepository.findByEmail("budi@mail.com")).thenReturn(Optional.empty());

        assertThrows(UsernameNotFoundException.class, () -> {
            userDetailsService.loadUserByUsername("budi@mail.com");
        });
    }
}
