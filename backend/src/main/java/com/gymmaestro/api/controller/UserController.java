package com.gymmaestro.api.controller;

import com.gymmaestro.api.entity.User;
import com.gymmaestro.api.model.request.SearchUserRequest;
import com.gymmaestro.api.model.request.UserRequest;
import com.gymmaestro.api.model.response.ApiResponse;
import com.gymmaestro.api.model.response.CommonResponse;
import com.gymmaestro.api.model.response.PagingResponse;
import com.gymmaestro.api.model.response.UserResponse;
import com.gymmaestro.api.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Tag(name = "User", description = "API untuk mengelola profil pengguna")
public class UserController {

    private final UserService userService;

    @PreAuthorize("isAuthenticated()")
    @PutMapping("/users")
    @Operation(
            summary = "Update Profil Pengguna",
            description = "Endpoint untuk memperbarui profil pengguna. Harus terautentikasi untuk mengaksesnya."
    )
    public ApiResponse<UserResponse> updateProfile(
            @Parameter(description = "Data profil pengguna yang akan diperbarui")
            @ModelAttribute UserRequest request,

            @Parameter(description = "Informasi pengguna yang sedang login")
            @AuthenticationPrincipal UserDetails userDetails) {

        String email = userDetails.getUsername();
        return userService.updateUserProfile(request, email);
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/users")
    @Operation(summary = "Get All Users", description = "Mengambil semua user dengan opsi filter dan paging")
    public ResponseEntity<CommonResponse<List<User>>> getAllUsers(
            @Parameter(description = "Halaman saat ini") @RequestParam(name = "page", defaultValue = "1") Integer page,
            @Parameter(description = "Jumlah item per halaman") @RequestParam(name = "size", defaultValue = "10") Integer size,
            @Parameter(description = "Field untuk sorting") @RequestParam(name = "sortBy", defaultValue = "name") String sortBy,
            @Parameter(description = "Arah sorting: asc/desc") @RequestParam(name = "direction", defaultValue = "asc") String direction,
            @RequestParam(name = "name", required = false) String name,
            @RequestParam(name = "email", required = false) String email,
            @RequestParam(name = "address", required = false) String address,
            @RequestParam(name = "birthDate", required = false) LocalDate birthDate,
            @RequestParam(name = "role", required = false) String role
    ) {
        SearchUserRequest request = SearchUserRequest.builder()
                .page(page)
                .size(size)
                .sortBy(sortBy)
                .direction(direction)
                .name(name)
                .email(email)
                .address(address)
                .birthDate(birthDate)
                .role(role)
                .build();

        Page<User> users = userService.getAllUsers(request);

        PagingResponse paging = PagingResponse.builder()
                .page(users.getNumber() + 1)
                .size(users.getSize())
                .totalPages(users.getTotalPages())
                .totalElement(users.getTotalElements())
                .hasNext(users.hasNext())
                .hasPrevious(users.hasPrevious())
                .build();

        CommonResponse<List<User>> response = CommonResponse.<List<User>>builder()
                .statusCode(HttpStatus.OK.value())
                .message("Success Get All Users")
                .data(users.getContent())
                .paging(paging)
                .build();

        return ResponseEntity.ok(response);
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/users/{id}")
    @Operation(
            summary = "Get User by ID",
            description = "Mengambil data user berdasarkan ID. Harus terautentikasi untuk mengaksesnya."
    )
    public ResponseEntity<ApiResponse<UserResponse>> getUserById(
            @Parameter(description = "ID user yang ingin diambil") @PathVariable String id) {

        ApiResponse<UserResponse> response = userService.getUserById(id);
        return ResponseEntity.ok(response);
    }

    @PreAuthorize("isAuthenticated()")
    @DeleteMapping("/users/{id}")
    @Operation(
            summary = "Delete User by ID",
            description = "Menghapus user berdasarkan ID. Harus terautentikasi untuk mengaksesnya."
    )
    public ResponseEntity<ApiResponse<String>> deleteUser(
            @Parameter(description = "ID user yang ingin dihapus") @PathVariable String id) {

        ApiResponse<String> response = userService.deleteUserById(id);
        return ResponseEntity.ok(response);
    }


}
