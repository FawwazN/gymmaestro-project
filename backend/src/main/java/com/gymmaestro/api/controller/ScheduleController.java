package com.gymmaestro.api.controller;

import com.gymmaestro.api.model.request.CreateScheduleRequest;
import com.gymmaestro.api.model.request.SearchScheduleRequest;
import com.gymmaestro.api.model.request.UpdateScheduleRequest;
import com.gymmaestro.api.model.response.CommonResponse;
import com.gymmaestro.api.model.response.PagingResponse;
import com.gymmaestro.api.model.response.ScheduleResponse;
import com.gymmaestro.api.service.ScheduleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/schedules")
@RequiredArgsConstructor
@Tag(name = "Schedule", description = "API untuk manajemen jadwal sesi latihan")
public class ScheduleController {

    private final ScheduleService scheduleService;

    @Operation(
            summary = "Request pilih trainer",
            description = "Member request trainernya siapa sebelum membuat jadwal."
    )
    @PreAuthorize("isAuthenticated()")
    @PostMapping("/member/requestTrainer")
    public ResponseEntity<CommonResponse<ScheduleResponse>> requestTrainer(@ModelAttribute CreateScheduleRequest request) {
        ScheduleResponse response = scheduleService.requestCreateSchedule(request);
        return ResponseEntity.ok(CommonResponse.<ScheduleResponse>builder()
                .statusCode(200)
                .message("Request schedule successfully")
                .data(response)
                .build());
    }

    @Operation(
            summary = "Approve member",
            description = "Trainer menyetujui member mana yang memilihnya."
    )
    @PreAuthorize("isAuthenticated()")
    @PutMapping("/approveMember/{id}")
    public ResponseEntity<CommonResponse<ScheduleResponse>> approveMember(@PathVariable Integer id) {
        ScheduleResponse response = scheduleService.approvedMember(id);
        return ResponseEntity.ok(CommonResponse.<ScheduleResponse>builder()
                .statusCode(200)
                .message("Approve schedule successfully")
                .data(response)
                .build());
    }

    @Operation(
            summary = "Request Session dan Hari",
            description = "Merequest jadwal dan hari yang baru kepada trainer."
    )
    @PreAuthorize("isAuthenticated()")
    @PutMapping("/member/requestSchedule")
    public ResponseEntity<CommonResponse<ScheduleResponse>> requestSchedule(@ModelAttribute UpdateScheduleRequest request) {
        ScheduleResponse response = scheduleService.requestSessionSchedule(request);
        return ResponseEntity.ok(CommonResponse.<ScheduleResponse>builder()
                .statusCode(200)
                .message("Request schedule successfully")
                .data(response)
                .build());
    }

    @Operation(
            summary = "Approve schedule",
            description = "Trainer menyetujui schedule yang dibuat ulang."
    )
    @PreAuthorize("isAuthenticated()")
    @PutMapping("/approveSchedule/{id}")
    public ResponseEntity<CommonResponse<ScheduleResponse>> approveSchedule(@PathVariable Integer id) {
        ScheduleResponse response = scheduleService.approvedSessionSchedule(id);
        return ResponseEntity.ok(CommonResponse.<ScheduleResponse>builder()
                .statusCode(200)
                .message("Approve schedule successfully")
                .data(response)
                .build());
    }

    @Operation(
            summary = "Reject Request",
            description = "Trainer tidak menyetujui member atau jadwal yang di request."
    )
    @PreAuthorize("isAuthenticated()")
    @PutMapping("/rejectRequest/{id}")
    public ResponseEntity<CommonResponse<ScheduleResponse>> rejectRequest(@PathVariable Integer id) {
        ScheduleResponse response = scheduleService.rejectRequest(id);
        return ResponseEntity.ok(CommonResponse.<ScheduleResponse>builder()
                .statusCode(200)
                .message("Reject schedule successfully")
                .data(response)
                .build());
    }

    @Operation(
            summary = "Update Jadwal",
            description = "Memperbarui jadwal sesi latihan yang ada. Hanya dapat diakses oleh ADMIN."
    )
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping
    public ResponseEntity<CommonResponse<ScheduleResponse>> update(@ModelAttribute UpdateScheduleRequest request) {
        ScheduleResponse response = scheduleService.update(request);
        return ResponseEntity.ok(CommonResponse.<ScheduleResponse>builder()
                .statusCode(200)
                .message("Schedule updated successfully")
                .data(response)
                .build());
    }

    @Operation(
            summary = "Ambil Semua Jadwal",
            description = "Mengambil semua jadwal sesi latihan yang tersedia."
    )
    @GetMapping
    public ResponseEntity<CommonResponse<List<ScheduleResponse>>> getAll(
            @Parameter(description = "Halaman saat ini")
            @RequestParam(name = "page", defaultValue = "1") Integer page,

            @Parameter(description = "Jumlah item per halaman")
            @RequestParam(name = "size", defaultValue = "10") Integer size,

            @Parameter(description = "Field untuk sorting")
            @RequestParam(name = "sortBy", defaultValue = "createdAt") String sortBy,

            @Parameter(description = "Arah sorting: asc/desc")
            @RequestParam(name = "direction", defaultValue = "desc") String direction,

            @Parameter(description = "Id member untuk filter (opsional)")
            @RequestParam(name = "id_member", required = false) Integer id_member,

            @Parameter(description = "Id trainer untuk filter (opsional)")
            @RequestParam(name = "id_trainer", required = false) Integer id_trainer,

            @Parameter(description = "Hari untuk filter (opsional)")
            @RequestParam(name = "day", required = false) String day,

            @Parameter(description = "Status jadwal untuk filter (opsional)")
            @RequestParam(name = "status", required = false) String status
            ) {
        SearchScheduleRequest request = SearchScheduleRequest.builder()
                .page(page)
                .size(size)
                .sortBy(sortBy)
                .direction(direction)
                .id_member(id_member)
                .id_trainer(id_trainer)
                .day(day)
                .status(status)
                .build();

        Page<ScheduleResponse> result = scheduleService.getAll(request);

        PagingResponse pagingResponse = PagingResponse.builder()
                .totalPages(result.getTotalPages())
                .totalElement(result.getTotalElements())
                .page(result.getNumber() + 1)
                .size(result.getSize())
                .hasNext(result.hasNext())
                .hasPrevious(result.hasPrevious())
                .build();

        CommonResponse<List<ScheduleResponse>> response = CommonResponse.<List<ScheduleResponse>>builder()
                .statusCode(HttpStatus.OK.value())
                .message("Successfully retrieved schedule data")
                .data(result.getContent())
                .paging(pagingResponse)
                .build();

        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "Ambil Jadwal Berdasarkan ID",
            description = "Mengambil detail jadwal berdasarkan ID."
    )
    @GetMapping("/{id}")
    public ResponseEntity<CommonResponse<ScheduleResponse>> getById(
            @Parameter(description = "ID dari jadwal yang ingin diambil", example = "1")
            @PathVariable Integer id) {
        ScheduleResponse response = scheduleService.getById(id);
        return ResponseEntity.ok(CommonResponse.<ScheduleResponse>builder()
                .statusCode(200)
                .message("Schedule detail")
                .data(response)
                .build());
    }

    @Operation(
            summary = "Hapus Jadwal",
            description = "Menghapus jadwal berdasarkan ID. Hanya dapat diakses oleh ADMIN."
    )
    @DeleteMapping("/{id}")
    public ResponseEntity<CommonResponse<Void>> delete(
            @Parameter(description = "ID dari jadwal yang ingin dihapus", example = "1")
            @PathVariable Integer id) {
        scheduleService.delete(id);
        return ResponseEntity.ok(CommonResponse.<Void>builder()
                .statusCode(200)
                .message("Schedule deleted successfully")
                .build());
    }

    @Operation(
            summary = "Create Schedule Biasa (langsung approve)",
            description = "Membuat jadwal sesi latihan langsung oleh admin atau trainer tanpa proses request."
    )
    @PreAuthorize("hasRole('ADMIN') or hasRole('TRAINER')")
    @PostMapping
    public ResponseEntity<CommonResponse<ScheduleResponse>> createSchedule(@ModelAttribute CreateScheduleRequest request) {
        ScheduleResponse response = scheduleService.createSchedule(request);
        return ResponseEntity.ok(CommonResponse.<ScheduleResponse>builder()
                .statusCode(200)
                .message("Schedule created successfully")
                .data(response)
                .build());
    }

}
