package com.gymmaestro.api.controller;

import com.gymmaestro.api.entity.User;
import com.gymmaestro.api.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

@SpringBootTest
@ExtendWith(MockitoExtension.class)
class TestControllerTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private TestController testController;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(testController).build();
    }

    @Test
    void testGetUsers() throws Exception {
        User user1 = User.builder()
                .id("1")
                .name("Andi Susanto")
                .email("andi.susanto@gmail.com")
                .birthDate(LocalDate.of(1995, 5, 12))
                .address("Jl. Raya No. 12, Jakarta")
                .imageUrl("http://example.com/image1.jpg")
                .build();

        User user2 = User.builder()
                .id("2")
                .name("Siti Nurhaliza")
                .email("siti.nurhaliza@gmail.com")
                .birthDate(LocalDate.of(1992, 8, 23))
                .address("Jl. Melati No. 5, Surabaya")
                .imageUrl("http://example.com/image2.jpg")
                .build();

        List<User> users = Arrays.asList(user1, user2);

        when(userRepository.findAll()).thenReturn(users);

        mockMvc.perform(get("/api/test-users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Andi Susanto"))
                .andExpect(jsonPath("$[0].email").value("andi.susanto@gmail.com"))
                .andExpect(jsonPath("$[1].name").value("Siti Nurhaliza"))
                .andExpect(jsonPath("$[1].email").value("siti.nurhaliza@gmail.com"));
    }
}
