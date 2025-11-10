package com.gymmaestro.api.entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RoleTest {

    @Test
    void testRoleBuilder() {
        Role role = Role.builder()
                .id(1)
                .role("Pelatih")
                .build();

        assertEquals(1, role.getId());
        assertEquals("Pelatih", role.getRole());
    }
}
