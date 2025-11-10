package com.gymmaestro.api.config;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpRequest;
import org.springframework.http.client.ClientHttpRequestExecution;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.context.SecurityContextImpl;
import org.springframework.web.client.RestTemplate;

import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@SpringBootTest
@Import(RestTemplateConfig.class)
class RestTemplateConfigTest {

    private RestTemplateConfig.HeaderRequestInterceptor interceptor;

    @BeforeEach
    void setUp() {
        interceptor = new RestTemplateConfig.HeaderRequestInterceptor();
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Autowired
    private RestTemplateBuilder restTemplateBuilder;

    @Autowired
    private RestTemplateConfig config;

    @Test
    void testSecuredRestTemplateHasInterceptor() {
        RestTemplate restTemplate = config.securedRestTemplate(restTemplateBuilder);

        List<?> interceptors = restTemplate.getInterceptors();
        assertFalse(interceptors.isEmpty(), "Interceptors should not be empty");
        assertTrue(interceptors.get(0) instanceof RestTemplateConfig.HeaderRequestInterceptor,
                "First interceptor should be HeaderRequestInterceptor");
    }

    @Test
    void testMidtransRestTemplateIsCreated() {
        RestTemplate restTemplate = config.midtransRestTemplate();

        assertNotNull(restTemplate, "RestTemplate should not be null");
        assertTrue(restTemplate.getInterceptors().isEmpty(),
                "Midtrans RestTemplate should have no interceptors");
    }

    @Test
    void testInterceptAddsAuthorizationHeaderWhenAuthenticationPresent() throws IOException {
        // Arrange
        String token = "mocked-token";

        Authentication authentication = mock(Authentication.class);
        when(authentication.getCredentials()).thenReturn(token);

        SecurityContextHolder.setContext(new SecurityContextImpl(authentication));

        HttpRequest request = mock(HttpRequest.class);
        HttpHeaders headers = new HttpHeaders();
        when(request.getHeaders()).thenReturn(headers);

        ClientHttpRequestExecution execution = mock(ClientHttpRequestExecution.class);
        ClientHttpResponse response = mock(ClientHttpResponse.class);
        when(execution.execute(any(), any())).thenReturn(response);

        // Act
        ClientHttpResponse result = interceptor.intercept(request, new byte[0], execution);

        // Assert
        assertEquals("Bearer " + token, headers.getFirst(HttpHeaders.AUTHORIZATION));
        assertEquals(response, result);

        // Verify
        verify(execution, times(1)).execute(any(), any());
    }

    @Test
    void testInterceptWithoutAuthenticationDoesNotAddHeader() throws IOException {
        // Arrange
        SecurityContextHolder.clearContext(); // Pastikan tidak ada authentication

        HttpRequest request = mock(HttpRequest.class);
        HttpHeaders headers = new HttpHeaders();
        when(request.getHeaders()).thenReturn(headers);

        ClientHttpRequestExecution execution = mock(ClientHttpRequestExecution.class);
        ClientHttpResponse response = mock(ClientHttpResponse.class);
        when(execution.execute(any(), any())).thenReturn(response);

        // Act
        ClientHttpResponse result = interceptor.intercept(request, new byte[0], execution);

        // Assert
        assertNull(headers.getFirst(HttpHeaders.AUTHORIZATION));
        assertEquals(response, result);

        verify(execution, times(1)).execute(any(), any());
    }
}
