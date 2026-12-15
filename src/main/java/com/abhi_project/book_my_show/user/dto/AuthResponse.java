package com.abhi_project.book_my_show.user.dto;

public record AuthResponse(

    String accessToken,

    String tokenType,

    long expiresIn,

    UserResponse user

) {
}