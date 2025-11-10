package com.gymmaestro.api.controller;

import com.gymmaestro.api.entity.Session;
import com.gymmaestro.api.model.request.PromoCreateRequest;
import com.gymmaestro.api.model.request.SearchSessionRequest;
import com.gymmaestro.api.model.request.SessionCreateRequest;
import com.gymmaestro.api.model.response.CommonResponse;
import com.gymmaestro.api.model.response.PagingResponse;
import com.gymmaestro.api.model.response.SessionResponse;
import com.gymmaestro.api.service.SessionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalTime;
import java.util.List;

@RestController
@RequestMapping(path = "/api/v1/session")
@RequiredArgsConstructor
@Tag(name = "Session", description = "API untuk mengelola sesi gym")
public class SessionController {

    private final SessionService sessionService;

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    @Operation(summary = "Buat Sesi Baru", description = "Endpoint untuk membuat sesi gym baru. Hanya dapat diakses oleh ADMIN.")
    public ResponseEntity<CommonResponse<Session>> createNewSession(@ModelAttribute SessionCreateRequest request) {
        Session newSession = sessionService.create(request);
        CommonResponse<Session> response = CommonResponse.<Session>builder()
                .statusCode(HttpStatus.CREATED.value())
                .message("Succesfully Created Session")
                .data(newSession)
                .build();
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping(path = "/{id}")
    @Operation(summary = "Ambil Sesi Berdasarkan ID", description = "Mengambil detail sesi berdasarkan ID. Bisa diakses oleh user yang sudah login.")
    public ResponseEntity<Session> getSessionById(
            @Parameter(description = "ID dari sesi gym") @PathVariable Integer id) {
        Session session = sessionService.getById(id);
        return ResponseEntity.ok(session);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping
    @Operation(summary = "Update Sesi", description = "Memperbarui sesi gym yang sudah ada. Hanya dapat diakses oleh ADMIN.")
    public ResponseEntity<CommonResponse<Session>> updateSession(@ModelAttribute Session session) {
        Session updateSession = sessionService.update(session);
        CommonResponse<Session> response = CommonResponse.<Session>builder()
                .statusCode(HttpStatus.OK.value())
                .message("Succesfully Updated Session")
                .data(updateSession)
                .build();
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    @Operation(summary = "Hapus Sesi", description = "Menghapus sesi gym berdasarkan ID. Hanya dapat diakses oleh ADMIN.")
    public ResponseEntity<String> deleteById(
            @Parameter(description = "ID dari sesi gym yang akan dihapus") @PathVariable Integer id) {
        sessionService.deleteById(id);
        return ResponseEntity.ok("Succesfully Delete Session");
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping
    @Operation(summary = "List Semua Sesi", description = "Mengambil semua sesi dengan filter, sorting, dan pagination. Bisa diakses oleh user yang sudah login.")
    public ResponseEntity<CommonResponse<List<SessionResponse>>> getAll(
            @Parameter(description = "Halaman saat ini") @RequestParam(name = "page", defaultValue = "1") Integer page,
            @Parameter(description = "Jumlah item per halaman") @RequestParam(name = "size", defaultValue = "10") Integer size,
            @Parameter(description = "Field untuk sorting") @RequestParam(name = "sortBy", defaultValue = "startTime") String sortBy,
            @Parameter(description = "Arah sorting: asc/desc") @RequestParam(name = "direction", defaultValue = "asc") String direction,
            @Parameter(description = "Waktu mulai sesi untuk filter (opsional)") @RequestParam(name = "startTime", required = false) LocalTime startTime,
            @Parameter(description = "Waktu selesai sesi untuk filter (opsional)") @RequestParam(name = "endTime", required = false) LocalTime endTime,
            @Parameter(description = "Harga sesi untuk filter (opsional)") @RequestParam(name = "price", required = false) Integer price
    ) {
        SearchSessionRequest request = SearchSessionRequest.builder()
                .page(page)
                .size(size)
                .sortBy(sortBy)
                .direction(direction)
                .startTime(startTime)
                .endTime(endTime)
                .price(price)
                .build();
        Page<SessionResponse> sessions = sessionService.getAll(request);

        PagingResponse pagingResponse = PagingResponse.builder()
                .totalPages(sessions.getTotalPages())
                .totalElement(sessions.getTotalElements())
                .page(sessions.getPageable().getPageNumber() + 1)
                .size(sessions.getPageable().getPageSize())
                .hasNext(sessions.hasNext())
                .hasPrevious(sessions.hasPrevious())
                .build();

        CommonResponse<List<SessionResponse>> response = CommonResponse.<List<SessionResponse>>builder()
                .statusCode(HttpStatus.OK.value())
                .message("Succes Get Session")
                .data(sessions.getContent())
                .paging(pagingResponse)
                .build();
        return ResponseEntity.ok(response);
    }
}
