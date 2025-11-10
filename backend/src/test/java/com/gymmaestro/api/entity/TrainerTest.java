package com.gymmaestro.api.entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.util.Date;

class TrainerTest {

    @Test
    void testTrainerBuilder() {
        User user = User.builder()
                .id("abc123")
                .role(new Role(1, "Trainer"))
                .name("Andi Prasetya")
                .email("andi@example.com")
                .password("password123")
                .birthDate(LocalDate.of(1990, 5, 15))
                .address("Jl. Raya No. 123, Jakarta")
                .imageUrl("http://example.com/image.jpg")
                .build();

        Trainer trainer = Trainer.builder()
                .id(1)
                .user(user)
                .bio("Experienced fitness trainer")
                .capacity(10)
                .createdAt(new Date())
                .build();

        assertEquals(1, trainer.getId());
        assertEquals("Andi Prasetya", trainer.getUser().getName());
        assertEquals("Experienced fitness trainer", trainer.getBio());
        assertEquals(10, trainer.getCapacity());
        assertNotNull(trainer.getCreatedAt());
    }
}
