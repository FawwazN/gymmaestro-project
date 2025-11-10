package com.gymmaestro.api.controller;

import com.gymmaestro.api.entity.Presence;
import com.gymmaestro.api.model.request.PresenceRequest;
import com.gymmaestro.api.model.request.SearchPresenceRequest;
import com.gymmaestro.api.model.response.CommonResponse;
import com.gymmaestro.api.model.response.PagingResponse;
import com.gymmaestro.api.model.response.PresenceResponse;
import com.gymmaestro.api.service.PresenceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/api/v1/presence")
@RequiredArgsConstructor
@Tag(name = "Presence", description = "API untuk mencatat dan mengambil data kehadiran member")
public class PresenceController {

    private final PresenceService presenceService;

    @Operation(
            summary = "Buat Kehadiran Member",
            description = "Mencatat kehadiran member. Hanya dapat diakses oleh role MEMBER."
    )
    @PreAuthorize("hasAnyRole('MEMBER', 'ADMIN')")
    @PostMapping
    public ResponseEntity<CommonResponse<PresenceResponse>> createPresence(
            @ModelAttribute PresenceRequest request) {
        PresenceResponse presence = presenceService.createPresence(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(
                CommonResponse.<PresenceResponse>builder()
                        .statusCode(HttpStatus.CREATED.value())
                        .message("Presence created successfully")
                        .data(presence)
                        .build()
        );
    }

    @Operation(
            summary = "Ambil Semua Kehadiran",
            description = "Mengambil seluruh data kehadiran yang tercatat di sistem. Tidak membutuhkan autentikasi."
    )
    @GetMapping
    public ResponseEntity<CommonResponse<List<PresenceResponse>>> getAll(
            @Parameter(description = "Halaman saat ini") @RequestParam(name = "page", defaultValue = "1") Integer page,
            @Parameter(description = "Jumlah item per halaman") @RequestParam(name = "size", defaultValue = "10") Integer size,
            @Parameter(description = "Field untuk sorting") @RequestParam(name = "sortBy", defaultValue = "presenceDatetime") String sortBy,
            @Parameter(description = "Arah sorting: asc/desc") @RequestParam(name = "direction", defaultValue = "desc") String direction,
            @Parameter(description = "Nama member untuk filter (opsional)") @RequestParam(name = "name", required = false) String name,
            @Parameter(description = "Tanggal kehadiran untuk filter (opsional)") @RequestParam(name = "presenceDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) Date presenceDate
    ) {
        SearchPresenceRequest request = SearchPresenceRequest.builder()
                .page(page)
                .size(size)
                .sortBy(sortBy)
                .direction(direction)
                .name(name)
                .presenceDate(presenceDate)
                .build();

        Page<PresenceResponse> presencePage = presenceService.getAllPresence(request);

        PagingResponse pagingResponse = PagingResponse.builder()
                .totalPages(presencePage.getTotalPages())
                .totalElement(presencePage.getTotalElements())
                .page(presencePage.getPageable().getPageNumber() + 1)
                .size(presencePage.getPageable().getPageSize())
                .hasNext(presencePage.hasNext())
                .hasPrevious(presencePage.hasPrevious())
                .build();

        CommonResponse<List<PresenceResponse>> response = CommonResponse.<List<PresenceResponse>>builder()
                .statusCode(HttpStatus.OK.value())
                .message("Success Get Presence")
                .data(presencePage.getContent())
                .paging(pagingResponse)
                .build();

        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "Ambil Kehadiran Berdasarkan Tanggal",
            description = "Mengambil daftar kehadiran berdasarkan tanggal tertentu. Format tanggal harus 'yyyy-MM-dd'."
    )
    @GetMapping("/by-date")
    public ResponseEntity<CommonResponse<List<PresenceResponse>>> getPresenceByDate(
            @Parameter(
                    description = "Tanggal untuk mengambil data kehadiran (format: yyyy-MM-dd)",
                    example = "2025-04-21",
                    required = true
            )
            @RequestParam("date") @DateTimeFormat(pattern = "yyyy-MM-dd") Date date) {
        List<PresenceResponse> list = presenceService.getAllPresenceByDate(date);
        return ResponseEntity.ok(
                CommonResponse.<List<PresenceResponse>>builder()
                        .statusCode(HttpStatus.OK.value())
                        .message("Presence records for the date retrieved")
                        .data(list)
                        .build()
        );
    }
}
