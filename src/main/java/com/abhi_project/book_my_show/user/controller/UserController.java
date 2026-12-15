
package com.abhi_project.book_my_show.user.controller;

import java.security.Principal;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.abhi_project.book_my_show.common.dto.PageResponse;
import com.abhi_project.book_my_show.user.dto.*;
import com.abhi_project.book_my_show.user.service.UserService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {

        this.userService = userService;
    }

    // 1. Get own profile

    @GetMapping("/me")
    public ResponseEntity<UserResponse> getProfile(
            Principal principal) {

        return ResponseEntity.ok(
                userService.getProfile(
                        principal.getName()
                )
        );
    }

    // 2. Update own profile

    @PutMapping("/me")
    public ResponseEntity<UserResponse> updateProfile(
            Principal principal,
            @Valid @RequestBody UpdateProfileRequest request) {

        return ResponseEntity.ok(
                userService.updateProfile(
                        principal.getName(),
                        request
                )
        );
    }

    // 3. Get user by ID - Admin

    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getUserById(
            @PathVariable @Positive Long id) {

        return ResponseEntity.ok(
                userService.getUserById(id)
        );
    }

    // 4. Get all users - Admin

    @GetMapping
    public ResponseEntity<PageResponse<UserResponse>> getAllUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        return ResponseEntity.ok(
                userService.getAllUsers(page, size)
        );
    }

    // 5. Update user status - Admin

    @PatchMapping("/{id}/status")
    public ResponseEntity<UserResponse> updateUserStatus(
            @PathVariable @Positive Long id,
            @RequestParam boolean active) {

        return ResponseEntity.ok(
                userService.updateUserStatus(id, active)
        );
    }
}
