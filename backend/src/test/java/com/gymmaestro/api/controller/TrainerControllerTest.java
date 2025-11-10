package com.gymmaestro.api.controller;

import com.gymmaestro.api.model.request.CreateTrainerRequest;
import com.gymmaestro.api.model.request.SearchTrainerRequest;
import com.gymmaestro.api.model.request.UpdateTrainerRequest;
import com.gymmaestro.api.model.response.CommonResponse;
import com.gymmaestro.api.model.response.PagingResponse;
import com.gymmaestro.api.model.response.TrainerResponse;
import com.gymmaestro.api.model.response.UserResponse;
import com.gymmaestro.api.service.TrainerService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class TrainerControllerTest {

    @Mock
    private TrainerService trainerService;

    @InjectMocks
    private TrainerController trainerController;

    @Test
    void create_shouldReturnOkAndTrainerResponse() {
        MultipartFile mockImage = new MockMultipartFile("image", "image.png", "image/png", "some image".getBytes());
        CreateTrainerRequest request = CreateTrainerRequest.builder()
                .name("John Doe")
                .email("john.doe@example.com")
                .password("password")
                .birthDate(LocalDate.of(1990, 1, 15))
                .address("123 Main St")
                .imageUrl(mockImage)
                .bio("Experienced trainer")
                .capacity(10)
                .build();
        UserResponse userResponse = UserResponse.builder().id("1").email("john.doe@example.com").name("John Doe").build();
        TrainerResponse expectedResponse = TrainerResponse.builder()
                .id(1)
                .user(userResponse)
                .bio("Experienced trainer")
                .capacity(10)
                .createdAt(new Date())
                .build();
        when(trainerService.create(any(CreateTrainerRequest.class))).thenReturn(expectedResponse);

        ResponseEntity<CommonResponse<TrainerResponse>> response = trainerController.create(request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(200, response.getBody().getStatusCode());
        assertEquals("Trainer created successfully", response.getBody().getMessage());
        assertEquals(expectedResponse, response.getBody().getData());
        verify(trainerService, times(1)).create(request);
    }

    @Test
    void getAll_shouldReturnOkAndListOfTrainerResponsesWithPagination() {
        int page = 1;
        int size = 10;
        String sortBy = "createdAt";
        String direction = "desc";

        UserResponse userResponse = UserResponse.builder().id("1").email("john@example.com").name("John").build();
        TrainerResponse trainerResponse = TrainerResponse.builder()
                .id(1)
                .user(userResponse)
                .bio("Bio")
                .capacity(5)
                .createdAt(new Date())
                .build();

        List<TrainerResponse> trainerList = Collections.singletonList(trainerResponse);
        Page<TrainerResponse> pageResult = new PageImpl<>(trainerList);

        when(trainerService.getAll(any(SearchTrainerRequest.class))).thenReturn(pageResult);

        ResponseEntity<CommonResponse<List<TrainerResponse>>> response = trainerController.getAll(
                page, size, sortBy, direction, null, null, null, null, null, null
        );

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(200, response.getBody().getStatusCode());
        assertEquals("Berhasil mengambil data trainer", response.getBody().getMessage());
        assertNotNull(response.getBody().getData());
        verify(trainerService, times(1)).getAll(any(SearchTrainerRequest.class));
    }

    @Test
    void getById_shouldReturnOkAndTrainerResponse() {
        int id = 1;
        UserResponse userResponse = UserResponse.builder().id("1").email("trainer@example.com").name("Trainer").build();
        TrainerResponse expectedResponse = TrainerResponse.builder()
                .id(id)
                .user(userResponse)
                .bio("Test Bio")
                .capacity(15)
                .createdAt(new Date())
                .build();

        when(trainerService.getById(id)).thenReturn(expectedResponse);

        ResponseEntity<CommonResponse<TrainerResponse>> response = trainerController.getById(id);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(200, response.getBody().getStatusCode());
        assertEquals("Trainer found", response.getBody().getMessage());
        assertEquals(expectedResponse, response.getBody().getData());
        verify(trainerService, times(1)).getById(id);
    }

    @Test
    void update_shouldReturnOkAndTrainerResponse() {
        UpdateTrainerRequest request = UpdateTrainerRequest.builder()
                .bio("Updated Bio")
                .capacity(20)
                .build();

        UserResponse userResponse = UserResponse.builder().id("1").email("trainer@example.com").name("Trainer").build();
        TrainerResponse expectedResponse = TrainerResponse.builder()
                .id(1)
                .user(userResponse)
                .bio("Updated Bio")
                .capacity(20)
                .createdAt(new Date())
                .build();

        when(trainerService.update(request)).thenReturn(expectedResponse);

        ResponseEntity<CommonResponse<TrainerResponse>> response = trainerController.update(request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(200, response.getBody().getStatusCode());
        assertEquals("Trainer updated successfully", response.getBody().getMessage());
        assertEquals(expectedResponse, response.getBody().getData());
        verify(trainerService, times(1)).update(request);
    }

    @Test
    void delete_shouldReturnOk() {
        int id = 1;
        doNothing().when(trainerService).delete(id);

        ResponseEntity<CommonResponse<Void>> response = trainerController.delete(id);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(200, response.getBody().getStatusCode());
        assertEquals("Trainer deleted successfully", response.getBody().getMessage());
        assertNull(response.getBody().getData());
        verify(trainerService, times(1)).delete(id);
    }

    @Test
    void getByUserId_shouldReturnOkAndTrainerResponse() {
        String userId = "user-123";
        UserResponse userResponse = UserResponse.builder().id(userId).email("trainer@example.com").name("Trainer").build();
        TrainerResponse expectedResponse = TrainerResponse.builder()
                .id(1)
                .user(userResponse)
                .bio("Trainer Bio")
                .capacity(10)
                .createdAt(new Date())
                .build();

        when(trainerService.getByUserId(userId)).thenReturn(expectedResponse);

        ResponseEntity<CommonResponse<TrainerResponse>> response = trainerController.getByUserId(userId);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(200, response.getBody().getStatusCode());
        assertEquals("Trainer retrieved successfully", response.getBody().getMessage());
        assertEquals(expectedResponse, response.getBody().getData());
        verify(trainerService, times(1)).getByUserId(userId);
    }
}
