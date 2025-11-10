package com.gymmaestro.api.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gymmaestro.api.model.request.PresenceRequest;
import com.gymmaestro.api.model.request.SearchPresenceRequest;
import com.gymmaestro.api.model.response.CommonResponse;
import com.gymmaestro.api.model.response.PagingResponse;
import com.gymmaestro.api.model.response.PresenceResponse;
import com.gymmaestro.api.service.PresenceService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Arrays;
import java.util.Date;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class PresenceControllerTest {

    private MockMvc mockMvc;

    @Mock
    private PresenceService presenceService;

    @InjectMocks
    private PresenceController presenceController;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
        mockMvc = MockMvcBuilders.standaloneSetup(presenceController).build();
    }

    @Test
    void createPresence() throws Exception {
        PresenceRequest request = new PresenceRequest(1);
        PresenceResponse response = PresenceResponse.builder()
                .id_member(1)
                .name("Giovanni")
                .presenceDate(new Date())
                .build();

        when(presenceService.createPresence(any(PresenceRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/v1/presence")
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("id_member", "1"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.message").value("Presence created successfully"))
                .andExpect(jsonPath("$.data.id_member").value(1));
    }

    @Test
    void getAll() throws Exception {
        List<PresenceResponse> presenceList = Arrays.asList(
                PresenceResponse.builder().id_member(1).name("Giovanni").presenceDate(new Date()).build()
        );

        when(presenceService.getAllPresence(any(SearchPresenceRequest.class)))
                .thenReturn(new PageImpl<>(presenceList, PageRequest.of(0, 10), 1));

        mockMvc.perform(get("/api/v1/presence")
                        .param("page", "1")
                        .param("size", "10")
                        .param("sortBy", "presenceDatetime")
                        .param("direction", "desc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Success Get Presence"))
                .andExpect(jsonPath("$.data[0].id_member").value(1));
    }

    @Test
    void getPresenceByDate() throws Exception {
        Date testDate = new Date();
        String formattedDate = new java.text.SimpleDateFormat("yyyy-MM-dd").format(testDate);

        List<PresenceResponse> list = Arrays.asList(
                PresenceResponse.builder().id_member(1).name("Giovanni").presenceDate(testDate).build()
        );

        when(presenceService.getAllPresenceByDate(any(Date.class))).thenReturn(list);

        mockMvc.perform(get("/api/v1/presence/by-date")
                        .param("date", formattedDate))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Presence records for the date retrieved"))
                .andExpect(jsonPath("$.data[0].id_member").value(1));
    }
}
