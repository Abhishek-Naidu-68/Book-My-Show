
package com.abhi_project.book_my_show.city.mapper;

import org.springframework.stereotype.Component;

import com.abhi_project.book_my_show.city.dto.CityRequest;
import com.abhi_project.book_my_show.city.dto.CityResponse;
import com.abhi_project.book_my_show.city.entity.City;

@Component
public class CityMapper {

    public City toEntity(CityRequest request) {

        return new City(
                request.name(),
                request.state(),
                request.country()
        );
    }

    public CityResponse toResponse(City city) {

        return new CityResponse(
                city.getId(),
                city.getName(),
                city.getState(),
                city.getCountry(),
                city.isActive(),
                city.getCreatedAt(),
                city.getUpdatedAt()
        );
    }

    public void updateEntity(CityRequest request, City city) {

        city.setName(request.name());
        city.setState(request.state());
        city.setCountry(request.country());
    }
}
