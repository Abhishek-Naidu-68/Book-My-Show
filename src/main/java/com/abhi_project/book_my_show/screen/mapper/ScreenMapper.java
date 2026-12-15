
package com.abhi_project.book_my_show.screen.mapper;

import org.springframework.stereotype.Component;

import com.abhi_project.book_my_show.city.entity.City;
import com.abhi_project.book_my_show.screen.dto.ScreenRequest;
import com.abhi_project.book_my_show.screen.dto.ScreenResponse;
import com.abhi_project.book_my_show.screen.entity.Screen;
import com.abhi_project.book_my_show.theater.entity.Theatre;

@Component
public class ScreenMapper {

    public Screen toEntity(
            ScreenRequest request, Theatre theatre) {

        return new Screen(
                request.name(),
                request.screenType(),
                theatre
        );
    }

    public ScreenResponse toResponse(Screen screen) {

        Theatre theatre = screen.getTheatre();
        City city = theatre.getCity();

        boolean available = screen.isActive()
                && theatre.isActive()
                && city.isActive();

        return new ScreenResponse(
                screen.getId(),
                screen.getName(),
                screen.getScreenType(),

                theatre.getId(),
                theatre.getName(),

                city.getId(),
                city.getName(),

                screen.isActive(),
                available,

                screen.getCreatedAt(),
                screen.getUpdatedAt()
        );
    }

    public void updateEntity(
            ScreenRequest request, Screen screen) {

        screen.setName(request.name());
        screen.setScreenType(request.screenType());
    }
}
