package com.gymmaestro.api.constant;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ApiBashTest {

    @Test
    void testApiConstants() {
        assertEquals("/api/v1/auth", ApiBash.AUTH);
        assertEquals("/login", ApiBash.LOGIN);
        assertEquals("/register", ApiBash.REGISTER);
        assertEquals("/logout", ApiBash.LOGOUT);
    }

    @Test
    void testGetAllPaths() {
        String[] paths = ApiBash.getAllPaths();
        assertArrayEquals(new String[]{"/api/v1/auth", "/login", "/register", "/logout"}, paths);
    }
}
