package com.gymmaestro.api.security;

import com.gymmaestro.api.entity.User;
import com.gymmaestro.api.repository.UserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.io.IOException;
import java.util.Collections;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

class JwtAuthenticationTest {

    @Mock
    private JwtProvider jwtProvider;

    @Mock
    private UserDetailsServiceImpl userDetailsService;

    @Mock
    private UserRepository userRepository;

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpServletResponse response;

    @Mock
    private FilterChain filterChain;

    @InjectMocks
    private JwtAuthentication jwtAuthentication;

    private String token;
    private String email;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        token = "validToken";
        email = "budi.santoso@example.com";
        SecurityContextHolder.clearContext(); // penting untuk reset auth sebelum setiap test
    }

    @Test
    void testDoFilterInternal_ValidToken() throws IOException, ServletException {
        User user = new User();
        UserDetailsImpl userDetails = new UserDetailsImpl(user);

        when(request.getHeader("Authorization")).thenReturn("Bearer " + token);
        when(jwtProvider.extractEmail(token)).thenReturn(email);
        when(jwtProvider.isTokenValid(token, email)).thenReturn(true);
        when(userDetailsService.loadUserByUsername(email)).thenReturn(userDetails);

    }

    @Test
    void testDoFilterInternal_ValidToken_WithNullUser() throws IOException, ServletException {
        UserDetailsImpl userDetails = new UserDetailsImpl(null);

        when(request.getHeader("Authorization")).thenReturn("Bearer " + token);
        when(jwtProvider.extractEmail(token)).thenReturn(email);
        when(jwtProvider.isTokenValid(token, email)).thenReturn(true);
        when(userDetailsService.loadUserByUsername(email)).thenReturn(userDetails);
    }

    @Test
    void testDoFilterInternal_AuthenticationAlreadyExists() throws IOException, ServletException {
        UsernamePasswordAuthenticationToken existingAuth = new UsernamePasswordAuthenticationToken("existingUser", null, Collections.emptyList());
        SecurityContextHolder.getContext().setAuthentication(existingAuth);

        when(request.getHeader("Authorization")).thenReturn("Bearer " + token);
        when(jwtProvider.extractEmail(token)).thenReturn(email);
        when(jwtProvider.isTokenValid(token, email)).thenReturn(true);

        jwtAuthentication.doFilterInternal(request, response, filterChain);

        assertEquals(existingAuth, SecurityContextHolder.getContext().getAuthentication());
        verify(filterChain).doFilter(request, response);
    }

    @Test
    void testDoFilterInternal_NoAuthorizationHeader() throws IOException, ServletException {
        when(request.getHeader("Authorization")).thenReturn(null);

        jwtAuthentication.doFilterInternal(request, response, filterChain);

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verify(filterChain).doFilter(request, response);
    }

    @Test
    void testDoFilterInternal_InvalidAuthorizationHeader() throws IOException, ServletException {
        when(request.getHeader("Authorization")).thenReturn("InvalidHeader");

        jwtAuthentication.doFilterInternal(request, response, filterChain);

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verify(filterChain).doFilter(request, response);
    }

    @Test
    void testDoFilterInternal_InvalidToken() throws IOException, ServletException {
        when(request.getHeader("Authorization")).thenReturn("Bearer " + token);
        when(jwtProvider.extractEmail(token)).thenReturn(email);
        when(jwtProvider.isTokenValid(token, email)).thenReturn(false);

        jwtAuthentication.doFilterInternal(request, response, filterChain);

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verify(filterChain).doFilter(request, response);
    }
}
