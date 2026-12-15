package com.abhi_project.book_my_show.city.service;

import java.util.List;

import com.abhi_project.book_my_show.city.dto.CityRequest;
import com.abhi_project.book_my_show.city.dto.CityResponse;

public interface CityService {

    CityResponse createCity(CityRequest request);

    CityResponse getCityById(Long id);

    List<CityResponse> getAllCities();

    CityResponse updateCity(Long id, CityRequest request);

    void deleteCity(Long id);

    List<CityResponse> getActiveCities();

    List<CityResponse> searchCities(String name);

    CityResponse updateCityStatus(Long id, boolean active);
}