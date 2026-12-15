
package com.abhi_project.book_my_show.user.dto;

import java.util.Locale;

import jakarta.validation.constraints.*;

public record RegisterRequest(

    @NotBlank(message = "Full name is required")
    @Size(min = 2, max = 100)
    String fullName,

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email address")
    @Size(max = 254)
    String email,

    @NotBlank(message = "Password is required")
    @Size(min = 8, max = 72)
    String password,

    @Pattern(
        regexp = "\\+?[0-9]{10,14}",
        message = "Invalid phone number"
    )
    String phoneNumber

) {

    public RegisterRequest {

        fullName = fullName == null
                ? null : fullName.strip();

        email = email == null
                ? null
                : email.strip().toLowerCase(Locale.ROOT);

        phoneNumber = phoneNumber == null
                ? null : phoneNumber.strip();
    }
}
