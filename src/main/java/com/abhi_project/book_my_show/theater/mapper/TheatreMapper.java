
package com.abhi_project.book_my_show.theater.mapper;

import org.springframework.stereotype.Component;

import com.abhi_project.book_my_show.city.entity.City;
import com.abhi_project.book_my_show.theater.dto.TheatreRequest;
import com.abhi_project.book_my_show.theater.dto.TheatreResponse;
import com.abhi_project.book_my_show.theater.entity.Theatre;

@Component
public class TheatreMapper {

    public Theatre toEntity(TheatreRequest request, City city) {

        return new Theatre(
                request.name(),
                request.address(),
                request.postalCode(),
                city
        );
    }

    public TheatreResponse toResponse(Theatre theatre) {

        City city = theatre.getCity();

        return new TheatreResponse(
                theatre.getId(),
                theatre.getName(),
                theatre.getAddress(),
                theatre.getPostalCode(),

                city.getId(),
                city.getName(),
                city.getState(),
                city.getCountry(),

                theatre.isActive(),
                theatre.getCreatedAt(),
                theatre.getUpdatedAt()
        );
    }

    public void updateEntity(
            TheatreRequest request,
            Theatre theatre,
            City city) {

        theatre.setName(request.name());
        theatre.setAddress(request.address());
        theatre.setPostalCode(request.postalCode());
        theatre.setCity(city);
    }
}
