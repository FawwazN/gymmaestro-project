package com.gymmaestro.api.controller;

import com.gymmaestro.api.entity.Reservation;
import com.gymmaestro.api.entity.Role;
import com.gymmaestro.api.model.request.CreateReservationRequest;
import com.gymmaestro.api.model.request.SearchReservationRequest;
import com.gymmaestro.api.model.response.CommonResponse;
import com.gymmaestro.api.model.response.PagingResponse;
import com.gymmaestro.api.model.response.ReservationResponse;
import com.gymmaestro.api.service.ReservationService;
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

import java.time.LocalDate;
import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/api/v1/reservations")
@RequiredArgsConstructor
@Tag(name = "Reservation", description = "API untuk manajemen reservasi sesi latihan member")
public class ReservationController {

    private final ReservationService reservationService;

    @Operation(
            summary = "Buat Reservasi",
            description = "Membuat reservasi sesi latihan berdasarkan input dari member"
    )
    @PostMapping
    public ResponseEntity<CommonResponse<ReservationResponse>> createReservation(
            @RequestBody CreateReservationRequest request) {
        ReservationResponse reservation = reservationService.createReservation(request);
        CommonResponse<ReservationResponse> response = CommonResponse.<ReservationResponse>builder()
                .statusCode(HttpStatus.CREATED.value())
                .message("Reservation Created Successfully")
                .data(reservation)
                .build();
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(
            summary = "Ambil Semua Reservasi",
            description = "Hanya dapat diakses oleh ADMIN dan CASHIER. Mengambil semua data reservasi."
    )
    @PreAuthorize("hasAnyRole('ADMIN', 'CASHIER')")
    @GetMapping
    public ResponseEntity<CommonResponse<List<ReservationResponse>>> getAll(
            @Parameter(description = "Halaman saat ini")
            @RequestParam(name = "page", defaultValue = "1") Integer page,

            @Parameter(description = "Jumlah item per halaman")
            @RequestParam(name = "size", defaultValue = "10") Integer size,

            @Parameter(description = "Field untuk sorting")
            @RequestParam(name = "sortBy", defaultValue = "createdAt") String sortBy,

            @Parameter(description = "Arah sorting: asc/desc")
            @RequestParam(name = "direction", defaultValue = "desc") String direction,

            @Parameter(description = "Nama user untuk filter (opsional)")
            @RequestParam(name = "userName", required = false) String userName,

            @Parameter(description = "Kode reservation untuk filter (opsional)")
            @RequestParam(name = "reservationCode", required = false) String reservationCode,

            @Parameter(description = "Tanggal reservasi untuk filter (opsional)")
            @RequestParam(name = "date", required = false)
            @DateTimeFormat(pattern = "yyyy-MM-dd")
            LocalDate date
    ) {
        SearchReservationRequest request = SearchReservationRequest.builder()
                .page(page)
                .size(size)
                .sortBy(sortBy)
                .direction(direction)
                .userName(userName)
                .date(date)
                .reservationCode(reservationCode)
                .build();

        Page<ReservationResponse> result = reservationService.getAllReservations(request);

        PagingResponse pagingResponse = PagingResponse.builder()
                .totalPages(result.getTotalPages())
                .totalElement(result.getTotalElements())
                .page(result.getNumber() + 1)
                .size(result.getSize())
                .hasNext(result.hasNext())
                .hasPrevious(result.hasPrevious())
                .build();

        CommonResponse<List<ReservationResponse>> response = CommonResponse.<List<ReservationResponse>>builder()
                .statusCode(HttpStatus.OK.value())
                .message("Berhasil mengambil data reservasi")
                .data(result.getContent())
                .paging(pagingResponse)
                .build();

        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "Ambil Reservasi berdasarkan User",
            description = "Mengambil daftar reservasi berdasarkan user ID"
    )
    @GetMapping("/user/{userId}")
    public ResponseEntity<CommonResponse<List<Reservation>>> getByUser(
            @Parameter(description = "ID dari user", example = "1")
            @PathVariable String userId) {
        List<Reservation> reservations = reservationService.getReservationsByUser(userId);
        CommonResponse<List<Reservation>> response = CommonResponse.<List<Reservation>>builder()
                .statusCode(HttpStatus.OK.value())
                .message("Reservations by User Retrieved")
                .data(reservations)
                .build();
        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "Ambil Reservasi berdasarkan Status",
            description = "Mengambil daftar reservasi berdasarkan status (contoh: 'PENDING', 'APPROVED')"
    )
    @GetMapping("/status/{status}")
    public ResponseEntity<CommonResponse<List<Reservation>>> getByStatus(
            @Parameter(description = "Status dari reservasi", example = "PENDING")
            @PathVariable String status) {
        List<Reservation> reservations = reservationService.getReservationsByStatus(status);
        CommonResponse<List<Reservation>> response = CommonResponse.<List<Reservation>>builder()
                .statusCode(HttpStatus.OK.value())
                .message("Reservations by Status Retrieved")
                .data(reservations)
                .build();
        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "Ambil Reservasi berdasarkan Tanggal",
            description = "Mengambil daftar reservasi berdasarkan tanggal. Format: yyyy-MM-dd"
    )
    @GetMapping("/date")
    public ResponseEntity<CommonResponse<List<Reservation>>> getByDate(
            @Parameter(description = "Tanggal reservasi (format: yyyy-MM-dd)", example = "2025-04-21")
            @RequestParam("date") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        List<Reservation> reservations = reservationService.getReservationsByDate(date);
        CommonResponse<List<Reservation>> response = CommonResponse.<List<Reservation>>builder()
                .statusCode(HttpStatus.OK.value())
                .message("Reservations by Date Retrieved")
                .data(reservations)
                .build();
        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "Konfirmasi Reservasi",
            description = "Mengubah status reservasi dari BOOKED menjadi ACTIVE berdasarkan reservation code"
    )
    @PutMapping("/confirm/{reservationCode}")
    public ResponseEntity<CommonResponse<ReservationResponse>> confirmReservation(
            @PathVariable String reservationCode) {

        ReservationResponse reservation = reservationService.confirmReservation(reservationCode);
        CommonResponse<ReservationResponse> response = CommonResponse.<ReservationResponse>builder()
                .statusCode(HttpStatus.OK.value())
                .message("Reservation confirmed successfully")
                .data(reservation)
                .build();

        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "Revert Status Reservasi ke BOOKED",
            description = "Hanya dapat diakses oleh ADMIN dan CASHIER. Mengubah status reservasi menjadi BOOKED."
    )
    @PutMapping("/revert-booked/{id}")
    public ResponseEntity<CommonResponse<ReservationResponse>> revertReservation(
            @PathVariable Integer id) {
        ReservationResponse reservation = reservationService.revertReservationToBooked(id);
        CommonResponse<ReservationResponse> response = CommonResponse.<ReservationResponse>builder()
                .statusCode(HttpStatus.OK.value())
                .message("Reservation Status Reverted to BOOKED")
                .data(reservation)
                .build();
        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "Hapus Reservasi",
            description = "Menghapus reservasi beserta transaksi terkait berdasarkan ID."
    )
    @DeleteMapping("/{id}")
    public ResponseEntity<CommonResponse<ReservationResponse>> deleteReservation(
            @PathVariable("id") Integer id) {
        reservationService.deleteReservation(id);
        CommonResponse<ReservationResponse> response = CommonResponse.<ReservationResponse>builder()
                .statusCode(HttpStatus.OK.value())
                .message("Reservation Deleted Successfully")
                .data(null)
                .build();
        return ResponseEntity.ok(response);
    }


}
