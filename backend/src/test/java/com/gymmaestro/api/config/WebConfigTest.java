package com.gymmaestro.api.config;

import org.junit.jupiter.api.Test;
import org.springframework.web.servlet.config.annotation.CorsRegistration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;

import static org.junit.jupiter.api.Assertions.*;

class WebConfigTest {

    @Test
    void testAddCorsMappings() {
        WebConfig config = new WebConfig();

        CorsRegistryMock registry = new CorsRegistryMock();
        config.addCorsMappings(registry);

        assertTrue(registry.mappingAdded);
        assertArrayEquals(new String[]{"https://*.ngrok.io", "http://localhost:5173"}, registry.allowedOrigins);
        assertArrayEquals(new String[]{"GET", "POST", "PUT", "DELETE", "OPTIONS"}, registry.allowedMethods);
        assertEquals("*", registry.allowedHeaders);
        assertTrue(registry.credentialsAllowed);
    }

    static class CorsRegistryMock extends CorsRegistry {
        boolean mappingAdded = false;
        String[] allowedOrigins;
        String[] allowedMethods;
        String allowedHeaders;
        boolean credentialsAllowed = false;

        @Override
        public CorsRegistration addMapping(String pathPattern) {
            mappingAdded = pathPattern.equals("/**");
            return new CorsRegistration(pathPattern) {
                @Override
                public CorsRegistration allowedOriginPatterns(String... origins) {
                    allowedOrigins = origins;
                    return this;
                }

                @Override
                public CorsRegistration allowedMethods(String... methods) {
                    allowedMethods = methods;
                    return this;
                }

                @Override
                public CorsRegistration allowedHeaders(String... headers) {
                    if (headers.length == 1) {
                        allowedHeaders = headers[0];
                    }
                    return this;
                }

                @Override
                public CorsRegistration allowCredentials(boolean allowCredentials) {
                    credentialsAllowed = allowCredentials;
                    return this;
                }
            };
        }
    }
}
