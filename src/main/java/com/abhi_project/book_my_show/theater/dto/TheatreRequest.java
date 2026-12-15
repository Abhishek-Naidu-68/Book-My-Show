
package com.abhi_project.book_my_show.theater.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record TheatreRequest(

        @NotBlank(message = "Theatre name is required")
        @Size(max = 150, message = "Name cannot exceed 150 characters")
        String name,

        @NotBlank(message = "Address is required")
        @Size(max = 500, message = "Address cannot exceed 500 characters")
        String address,

        @NotBlank(message = "Postal code is required")
        @Size(max = 20, message = "Postal code cannot exceed 20 characters")
        String postalCode,

        @NotNull(message = "City ID is required")
        @Positive(message = "City ID must be positive")
        Long cityId

) {

    public TheatreRequest {
        name = name == null ? null : name.strip();
        address = address == null ? null : address.strip();
        postalCode = postalCode == null ? null : postalCode.strip();
    }
}
