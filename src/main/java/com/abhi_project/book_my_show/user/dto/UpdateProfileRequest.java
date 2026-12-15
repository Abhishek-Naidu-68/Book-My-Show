
package com.abhi_project.book_my_show.user.dto;

import jakarta.validation.constraints.*;

public record UpdateProfileRequest(

    @NotBlank(message = "Full name is required")
    @Size(min = 2, max = 100)
    String fullName,

    @Pattern(
        regexp = "\\+?[0-9]{10,14}",
        message = "Invalid phone number"
    )
    String phoneNumber

) {

    public UpdateProfileRequest {

        fullName = fullName == null
                ? null : fullName.strip();

        phoneNumber = phoneNumber == null
                ? null : phoneNumber.strip();
    }
}
