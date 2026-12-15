package com.abhi_project.book_my_show.user.dto;

import java.time.Instant;

import com.abhi_project.book_my_show.user.enums.Role;

public record UserResponse(

    Long id,

    String fullName,

    String email,

    String phoneNumber,

    Role role,

    boolean active,

    Instant createdAt,

    Instant updatedAt

) {
}