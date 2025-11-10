package com.gymmaestro.api.controller;

import com.gymmaestro.api.entity.Member;
import com.gymmaestro.api.model.request.CreateMemberRequest;
import com.gymmaestro.api.model.request.SearchMemberRequest;
import com.gymmaestro.api.model.response.CommonResponse;
import com.gymmaestro.api.model.response.MemberResponse;
import com.gymmaestro.api.model.response.PagingResponse;
import com.gymmaestro.api.service.MemberActivationService;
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
import java.util.List;

@RestController
@RequestMapping("/api/v1/member")
@RequiredArgsConstructor
@Tag(name = "Member Activation", description = "API untuk aktivasi, perpanjangan, penghapusan, dan pengambilan data member")
public class MemberActivationController {

    private final MemberActivationService memberActivationService;

    @Operation(
            summary = "Aktivasi Member",
            description = "Mengaktifkan keanggotaan baru berdasarkan data yang diberikan. Tidak memerlukan autentikasi."
    )
    @PostMapping("/activate")
    public ResponseEntity<CommonResponse<MemberResponse>> activateMember(
            @ModelAttribute CreateMemberRequest request) {
        MemberResponse member = memberActivationService.activateMember(request);
        CommonResponse<MemberResponse> response = CommonResponse.<MemberResponse>builder()
                .statusCode(HttpStatus.CREATED.value())
                .message("Member Activated Successfully")
                .data(member)
                .build();
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(
            summary = "Perpanjang Keanggotaan Member",
            description = "Memperpanjang masa aktif keanggotaan. Hanya dapat dilakukan oleh user dengan role MEMBER."
    )
    @PutMapping("/extend")
    public ResponseEntity<CommonResponse<MemberResponse>> extendMember(
            @ModelAttribute CreateMemberRequest request) {
        MemberResponse member = memberActivationService.extendMembership(request);
        CommonResponse<MemberResponse> response = CommonResponse.<MemberResponse>builder()
                .statusCode(HttpStatus.OK.value())
                .message("Member Extended Successfully")
                .data(member)
                .build();
        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "Hapus Member",
            description = "Menghapus status member dari user tertentu. Hanya dapat dilakukan oleh user dengan role ADMIN."
    )
    @DeleteMapping("/{userId}")
    public ResponseEntity<CommonResponse<String>> deleteMember(
            @Parameter(description = "ID user yang akan dihapus dari daftar member", required = true)
            @PathVariable String userId) {
        memberActivationService.deleteMember(userId);
        CommonResponse<String> response = CommonResponse.<String>builder()
                .statusCode(HttpStatus.OK.value())
                .message("Member Deleted Successfully")
                .data("User ID " + userId + " has been removed from member list.")
                .build();
        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "Ambil Semua Data Member",
            description = "Mengambil seluruh data member. Dapat diakses oleh user dengan role ADMIN atau CASHIER."
    )
    @PreAuthorize("hasAnyRole('ADMIN', 'CASHIER')")
    @GetMapping
    public ResponseEntity<CommonResponse<List<MemberResponse>>> getAll(
            @RequestParam(name = "page", defaultValue = "1") Integer page,
            @RequestParam(name = "size", defaultValue = "10") Integer size,
            @RequestParam(name = "sortBy", defaultValue = "id") String sortBy,
            @RequestParam(name = "direction", defaultValue = "desc") String direction,

            @RequestParam(name = "name", required = false) String name,
            @RequestParam(name = "email", required = false) String email,
            @RequestParam(name = "address", required = false) String address,
            @RequestParam(name = "birthDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate birthDate,
            @RequestParam(name = "isActive", required = false) Boolean isActive,
            @RequestParam(name = "joinDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate joinDate,
            @RequestParam(name = "expiredDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate expiredDate
    ) {
        SearchMemberRequest request = SearchMemberRequest.builder()
                .page(page)
                .size(size)
                .sortBy(sortBy)
                .direction(direction)
                .name(name)
                .email(email)
                .address(address)
                .birthDate(birthDate)
                .isActive(isActive)
                .joinDate(joinDate)
                .expiredDate(expiredDate)
                .build();

        Page<MemberResponse> result = memberActivationService.getAll(request);

        PagingResponse pagingResponse = PagingResponse.builder()
                .totalPages(result.getTotalPages())
                .totalElement(result.getTotalElements())
                .page(result.getNumber() + 1)
                .size(result.getSize())
                .hasNext(result.hasNext())
                .hasPrevious(result.hasPrevious())
                .build();

        CommonResponse<List<MemberResponse>> response = CommonResponse.<List<MemberResponse>>builder()
                .statusCode(HttpStatus.OK.value())
                .message("Successfully retrieved member data")
                .data(result.getContent())
                .paging(pagingResponse)
                .build();

        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "Ambil Data Member Berdasarkan ID",
            description = "Mengambil data member berdasarkan ID user."
    )
    @GetMapping("/{userId}")
    public ResponseEntity<CommonResponse<MemberResponse>> getMemberById(
            @Parameter(description = "ID user yang ingin diambil datanya", required = true)
            @PathVariable String userId) {

        MemberResponse member = memberActivationService.getMemberById(userId);

        CommonResponse<MemberResponse> response = CommonResponse.<MemberResponse>builder()
                .statusCode(HttpStatus.OK.value())
                .message("Successfully retrieved member data")
                .data(member)
                .build();

        return ResponseEntity.ok(response);
    }
}
