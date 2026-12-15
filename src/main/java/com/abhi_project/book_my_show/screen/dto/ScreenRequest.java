
package com.abhi_project.book_my_show.screen.dto;

import com.abhi_project.book_my_show.screen.enums.ScreenType;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record ScreenRequest(

        @NotBlank(message = "Screen name is required")
        @Size(max = 100, message = "Screen name cannot exceed 100 characters")
        String name,

        @NotNull(message = "Screen type is required")
        ScreenType screenType,

        @NotNull(message = "Theatre ID is required")
        @Positive(message = "Theatre ID must be positive")
        Long theatreId

) {

    public ScreenRequest {
        name = name == null ? null : name.strip();
    }
}
