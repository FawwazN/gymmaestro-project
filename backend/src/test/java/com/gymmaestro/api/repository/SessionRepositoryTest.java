package com.gymmaestro.api.repository;

import com.gymmaestro.api.entity.Session;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalTime;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class SessionRepositoryTest {

    @Autowired
    private SessionRepository sessionRepository;

    @Test
    @DisplayName("Should detect overlapping sessions correctly")
    void testFindOverlappingSessions() {
        Session existing = Session.builder()
                .startTime(LocalTime.of(10, 0))
                .endTime(LocalTime.of(12, 0))
                .price(50000)
                .createdAt(new Date())
                .build();
        sessionRepository.save(existing);

        List<Session> result1 = sessionRepository.findOverlappingSessions(
                LocalTime.of(8, 0), LocalTime.of(10, 0));
        assertFalse(result1.isEmpty(), "Should find overlapping session for 08:00 - 10:00");


        List<Session> result2 = sessionRepository.findOverlappingSessions(
                LocalTime.of(8, 0), LocalTime.of(11, 0));
        assertTrue(!result2.isEmpty(), "Should find overlapping session for 08:00 - 11:00");

        List<Session> result3 = sessionRepository.findOverlappingSessions(
                LocalTime.of(11, 0), LocalTime.of(13, 0));
        assertFalse(result3.isEmpty(), "Should find overlapping session for 11:00 - 13:00");

        List<Session> result4 = sessionRepository.findOverlappingSessions(
                LocalTime.of(8, 0), LocalTime.of(13, 0));
        assertFalse(result4.isEmpty(), "Should find overlapping session for 08:00 - 13:00");

        List<Session> result5 = sessionRepository.findOverlappingSessions(
                LocalTime.of(12, 0), LocalTime.of(14, 0));
        assertFalse(result5.isEmpty(), "Should find overlapping session for 12:00 - 14:00");
    }
}