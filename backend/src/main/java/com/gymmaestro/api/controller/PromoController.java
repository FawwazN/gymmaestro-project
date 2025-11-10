package com.gymmaestro.api.controller;

import com.gymmaestro.api.entity.Promo;
import com.gymmaestro.api.model.request.PromoCreateRequest;
import com.gymmaestro.api.model.request.SearchPromoRequest;
import com.gymmaestro.api.model.response.CommonResponse;
import com.gymmaestro.api.model.response.PagingResponse;
import com.gymmaestro.api.model.response.PromoResponse;
import com.gymmaestro.api.service.PromoService;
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
@RequestMapping(path = "/api/v1/promo")
@RequiredArgsConstructor
@Tag(name = "Promo", description = "API untuk mengelola data promo")
public class PromoController {

    private final PromoService promoService;

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    @Operation(summary = "Buat Promo Baru", description = "Endpoint untuk membuat promo baru. Hanya dapat diakses oleh ADMIN.")
    public ResponseEntity<CommonResponse<Promo>> createNewPromo(@ModelAttribute PromoCreateRequest request) {
        Promo newPromo = promoService.create(request);
        CommonResponse<Promo> response = CommonResponse.<Promo>builder()
                .statusCode(HttpStatus.CREATED.value())
                .message("Succesfully Created Promo")
                .data(newPromo)
                .build();
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping(path = "/{id}")
    @Operation(summary = "Ambil Promo Berdasarkan ID", description = "Mengambil detail promo berdasarkan ID. Bisa diakses oleh user yang sudah login.")
    public ResponseEntity<Promo> getPromoById(
            @Parameter(description = "ID dari promo") @PathVariable Integer id) {
        Promo promo = promoService.getById(id);
        return ResponseEntity.ok(promo);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping
    @Operation(summary = "Update Promo", description = "Memperbarui data promo. Hanya dapat diakses oleh ADMIN.")
    public ResponseEntity<CommonResponse<Promo>> updatePromo(@ModelAttribute Promo promo) {
        Promo updatePromo = promoService.update(promo);
        CommonResponse<Promo> response = CommonResponse.<Promo>builder()
                .statusCode(HttpStatus.OK.value())
                .message("Succesfully Updated Promo")
                .data(updatePromo)
                .build();
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    @Operation(summary = "Hapus Promo", description = "Menghapus promo berdasarkan ID. Hanya dapat diakses oleh ADMIN.")
    public ResponseEntity<String> deleteById(
            @Parameter(description = "ID dari promo yang akan dihapus") @PathVariable Integer id) {
        promoService.deleteByid(id);
        return ResponseEntity.ok("Successfully delete promo");
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping
    @Operation(summary = "List Promo", description = "Mengambil semua promo dengan filter, sorting dan pagination. Bisa diakses oleh user yang sudah login.")
    public ResponseEntity<CommonResponse<List<PromoResponse>>> getAll(
            @Parameter(description = "Halaman saat ini") @RequestParam(name = "page", defaultValue = "1") Integer page,
            @Parameter(description = "Jumlah item per halaman") @RequestParam(name = "size", defaultValue = "10") Integer size,
            @Parameter(description = "Field untuk sorting") @RequestParam(name = "sortBy", defaultValue = "expiredDate") String sortBy,
            @Parameter(description = "Arah sorting: asc/desc") @RequestParam(name = "direction", defaultValue = "asc") String direction,
            @Parameter(description = "Kode promo untuk filter (opsional)") @RequestParam(name = "promoCode", required = false) String promoCode
    ) {
        SearchPromoRequest request = SearchPromoRequest.builder()
                .page(page)
                .size(size)
                .sortBy(sortBy)
                .direction(direction)
                .promoCode(promoCode)
                .build();
        Page<PromoResponse> promos = promoService.getAll(request);

        PagingResponse pagingResponse = PagingResponse.builder()
                .totalPages(promos.getTotalPages())
                .totalElement(promos.getTotalElements())
                .page(promos.getPageable().getPageNumber() + 1)
                .size(promos.getPageable().getPageSize())
                .hasNext(promos.hasNext())
                .hasPrevious(promos.hasPrevious())
                .build();

        CommonResponse<List<PromoResponse>> response = CommonResponse.<List<PromoResponse>>builder()
                .statusCode(HttpStatus.OK.value())
                .message("Success Get Promo")
                .data(promos.getContent())
                .paging(pagingResponse)
                .build();
        return ResponseEntity.ok(response);
    }
}
