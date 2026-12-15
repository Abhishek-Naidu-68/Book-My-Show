package com.abhi_project.book_my_show.city.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CityRequest(

        @NotBlank(message = "City name is required") @Size(min = 2, max = 100, message = "City name must contain 2 to 100 characters") String name,

        @NotBlank(message = "State is required") @Size(min = 2, max = 100, message = "State must contain 2 to 100 characters") String state,

        @NotBlank(message = "Country is required") @Size(min = 2, max = 100, message = "Country must contain 2 to 100 characters") String country

) {

        public CityRequest {
                name = name == null ? null : name.strip();
                state = state == null ? null : state.strip();
                country = country == null ? null : country.strip();
        }
}
