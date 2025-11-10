package com.gymmaestro.api.controller;

import com.gymmaestro.api.model.request.CreateTrainerRequest;
import com.gymmaestro.api.model.request.SearchTrainerRequest;
import com.gymmaestro.api.model.request.UpdateTrainerRequest;
import com.gymmaestro.api.model.response.CommonResponse;
import com.gymmaestro.api.model.response.PagingResponse;
import com.gymmaestro.api.model.response.TrainerResponse;
import com.gymmaestro.api.service.TrainerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/trainer")
@RequiredArgsConstructor
@Tag(name = "Trainer", description = "API untuk manajemen pelatih gym")
public class TrainerController {

    private final TrainerService trainerService;

    @Operation(
            summary = "Buat Trainer Baru",
            description = "Endpoint untuk membuat data pelatih baru. Hanya dapat diakses oleh ADMIN."
    )
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<CommonResponse<TrainerResponse>> create(@ModelAttribute CreateTrainerRequest request) {
        TrainerResponse trainer = trainerService.create(request);
        return ResponseEntity.ok(CommonResponse.<TrainerResponse>builder()
                .statusCode(200)
                .message("Trainer created successfully")
                .data(trainer)
                .build());
    }

    @Operation(
            summary = "Ambil Semua Trainer",
            description = "Mengambil daftar semua pelatih yang terdaftar."
    )
    @GetMapping
    public ResponseEntity<CommonResponse<List<TrainerResponse>>> getAll(
            @RequestParam(name = "page", defaultValue = "1") Integer page,
            @RequestParam(name = "size", defaultValue = "10") Integer size,
            @RequestParam(name = "sortBy", defaultValue = "createdAt") String sortBy,
            @RequestParam(name = "direction", defaultValue = "desc") String direction,
            @RequestParam(name = "name", required = false) String name,
            @RequestParam(name = "email", required = false) String email,
            @RequestParam(name = "address", required = false) String address,
            @RequestParam(name = "birthDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate birthDate,
            @RequestParam(name = "capacity", required = false) Integer capacity,
            @RequestParam(name = "id_user", required = false) String id_user
    ) {
        SearchTrainerRequest request = SearchTrainerRequest.builder()
                .page(page)
                .size(size)
                .sortBy(sortBy)
                .direction(direction)
                .name(name)
                .email(email)
                .address(address)
                .birthDate(birthDate)
                .capacity(capacity)
                .id_user(id_user)
                .build();

        Page<TrainerResponse> result = trainerService.getAll(request);

        PagingResponse pagingResponse = PagingResponse.builder()
                .totalPages(result.getTotalPages())
                .totalElement(result.getTotalElements())
                .page(result.getNumber() + 1)
                .size(result.getSize())
                .hasNext(result.hasNext())
                .hasPrevious(result.hasPrevious())
                .build();

        CommonResponse<List<TrainerResponse>> response = CommonResponse.<List<TrainerResponse>>builder()
                .statusCode(200)
                .message("Berhasil mengambil data trainer")
                .data(result.getContent())
                .paging(pagingResponse)
                .build();

        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "Ambil Trainer Berdasarkan ID",
            description = "Mengambil data pelatih berdasarkan ID."
    )
    @GetMapping("/{id}")
    public ResponseEntity<CommonResponse<TrainerResponse>> getById(
            @Parameter(description = "ID dari trainer yang ingin diambil", example = "1")
            @PathVariable Integer id) {
        TrainerResponse trainer = trainerService.getById(id);
        return ResponseEntity.ok(CommonResponse.<TrainerResponse>builder()
                .statusCode(200)
                .message("Trainer found")
                .data(trainer)
                .build());
    }

    @Operation(
            summary = "Update Data Trainer",
            description = "Memperbarui data pelatih. Hanya dapat dilakukan oleh TRAINER itu sendiri."
    )
    @PutMapping
    public ResponseEntity<CommonResponse<TrainerResponse>> update(@ModelAttribute UpdateTrainerRequest request) {
        TrainerResponse trainer = trainerService.update(request);
        return ResponseEntity.ok(CommonResponse.<TrainerResponse>builder()
                .statusCode(200)
                .message("Trainer updated successfully")
                .data(trainer)
                .build());
    }

    @Operation(
            summary = "Hapus Trainer",
            description = "Menghapus data pelatih berdasarkan ID. Hanya dapat diakses oleh ADMIN."
    )
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<CommonResponse<Void>> delete(
            @Parameter(description = "ID dari trainer yang ingin dihapus", example = "1")
            @PathVariable Integer id) {
        trainerService.delete(id);
        return ResponseEntity.ok(CommonResponse.<Void>builder()
                .statusCode(200)
                .message("Trainer deleted successfully")
                .build());
    }

    @Operation(
            summary = "Ambil Trainer berdasarkan User ID",
            description = "Mengambil detail pelatih berdasarkan userId"
    )
    @GetMapping("/by-user/{userId}")
    public ResponseEntity<CommonResponse<TrainerResponse>> getByUserId(
            @PathVariable String userId) {
        TrainerResponse trainer = trainerService.getByUserId(userId);
        return ResponseEntity.ok(CommonResponse.<TrainerResponse>builder()
                .statusCode(200)
                .message("Trainer retrieved successfully")
                .data(trainer)
                .build());
    }

}
