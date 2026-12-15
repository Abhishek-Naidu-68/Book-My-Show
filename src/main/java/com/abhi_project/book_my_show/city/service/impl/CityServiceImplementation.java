package com.abhi_project.book_my_show.city.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;

import com.abhi_project.book_my_show.city.dto.CityRequest;
import com.abhi_project.book_my_show.city.dto.CityResponse;
import com.abhi_project.book_my_show.city.mapper.CityMapper;
import com.abhi_project.book_my_show.city.repository.CityRepository;
import com.abhi_project.book_my_show.city.service.CityService;
import org.springframework.transaction.annotation.Transactional;

import com.abhi_project.book_my_show.city.entity.City;
import com.abhi_project.book_my_show.common.exception.ResourceConflictException;
import com.abhi_project.book_my_show.common.exception.ResourceNotFoundException;

@Service
public class CityServiceImplementation implements CityService {

    private final CityRepository cityRepository;
    private final CityMapper cityMapper;

    public CityServiceImplementation(CityRepository cityRepository,CityMapper cityMapper) {
        this.cityRepository = cityRepository;
        this.cityMapper = cityMapper;
    }

    @Override
    @Transactional
    public CityResponse createCity(CityRequest request) {

        CityRequest normalizedRequest = request;

        boolean cityExists = cityRepository
            .existsByNameIgnoreCaseAndStateIgnoreCaseAndCountryIgnoreCase(
                    normalizedRequest.name(),
                    normalizedRequest.state(),
                    normalizedRequest.country()
            );
        if (cityExists) {
            throw new ResourceConflictException(
                "City already exists: "
                        + normalizedRequest.name()
                        + ", "
                        + normalizedRequest.state()
                        + ", "
                        + normalizedRequest.country()
            );
        }

        City city = cityMapper.toEntity(normalizedRequest);
        City savedCity = cityRepository.save(city);
        return cityMapper.toResponse(savedCity);
    }
    
    @Override
    @Transactional(readOnly = true)
    public CityResponse getCityById(Long id) {

        City city = cityRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "City not found with id: " + id
                ));

        return cityMapper.toResponse(city);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CityResponse> getAllCities() {

        return cityRepository.findAll()
            .stream()
            .map(cityMapper::toResponse)
            .toList();
    }

    
@Override
    @Transactional
    public CityResponse updateCity(Long id, CityRequest request) {

        City city = cityRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "City not found with id: " + id
                ));

        CityRequest normalizedRequest = request;

        boolean cityExists = cityRepository
            .existsByNameIgnoreCaseAndStateIgnoreCaseAndCountryIgnoreCaseAndIdNot(
                    normalizedRequest.name(),
                    normalizedRequest.state(),
                    normalizedRequest.country(),
                    id
            );

        if (cityExists) {
            throw new ResourceConflictException(
                "City already exists: "
                        + normalizedRequest.name()
                        + ", "
                        + normalizedRequest.state()
                        + ", "
                        + normalizedRequest.country()
            );
        }

        cityMapper.updateEntity(normalizedRequest, city);

        cityRepository.flush();

        return cityMapper.toResponse(city);
    }

    @Override
    @Transactional
    public void deleteCity(Long id) {

        City city = cityRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "City not found with id: " + id
                ));

        city.setActive(false);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CityResponse> getActiveCities() {

        return cityRepository.findByActiveTrueOrderByNameAsc()
            .stream()
            .map(cityMapper::toResponse)
            .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<CityResponse> searchCities(String name) {

        return cityRepository
            .findByNameContainingIgnoreCaseOrderByNameAsc(
                    name.strip()
            )
            .stream()
            .map(cityMapper::toResponse)
            .toList();
    }

    @Override
    @Transactional
    public CityResponse updateCityStatus(Long id, boolean active) {

        City city = cityRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "City not found with id: " + id
                ));

        city.setActive(active);

        cityRepository.flush();

        return cityMapper.toResponse(city);
    }
}
