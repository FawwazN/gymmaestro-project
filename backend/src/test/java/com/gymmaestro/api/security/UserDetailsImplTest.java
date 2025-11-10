package com.gymmaestro.api.security;

import com.gymmaestro.api.entity.Role;
import com.gymmaestro.api.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.Collection;

import static org.junit.jupiter.api.Assertions.*;

class UserDetailsImplTest {

    private User user;
    private UserDetailsImpl userDetails;

    @BeforeEach
    void setUp() {
        Role role = new Role(1, "USER");
        user = User.builder()
                .id("1")
                .role(role)
                .name("John Doe")
                .email("john.doe@example.com")
                .password("password")
                .birthDate(null)
                .address("Some Address")
                .imageUrl(null)
                .build();
        userDetails = new UserDetailsImpl(user);
    }

    @Test
    void testGetUsername() {
        assertEquals("john.doe@example.com", userDetails.getUsername());
    }

    @Test
    void testGetPassword() {
        assertEquals("password", userDetails.getPassword());
    }

    @Test
    void testGetAuthorities() {
        Collection<? extends GrantedAuthority> authorities = userDetails.getAuthorities();
        assertEquals(1, authorities.size());
        assertTrue(authorities.contains(new SimpleGrantedAuthority("ROLE_USER")));
    }

    @Test
    void testIsAccountNonExpired() {
        assertTrue(userDetails.isAccountNonExpired());
    }

    @Test
    void testIsAccountNonLocked() {
        assertTrue(userDetails.isAccountNonLocked());
    }

    @Test
    void testIsCredentialsNonExpired() {
        assertTrue(userDetails.isCredentialsNonExpired());
    }

    @Test
    void testIsEnabled() {
        assertTrue(userDetails.isEnabled());
    }

    @Test
    void testGetUser() {
        assertEquals(user, userDetails.getUser());
    }
}
