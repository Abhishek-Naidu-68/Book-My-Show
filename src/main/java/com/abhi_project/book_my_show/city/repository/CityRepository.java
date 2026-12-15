package com.abhi_project.book_my_show.city.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.abhi_project.book_my_show.city.entity.City;

@Repository
public interface CityRepository extends JpaRepository<City, Long> {
    boolean existsByNameIgnoreCaseAndStateIgnoreCaseAndCountryIgnoreCase(
            String name,
            String state,
            String country);

    boolean existsByNameIgnoreCaseAndStateIgnoreCaseAndCountryIgnoreCaseAndIdNot(
            String name,
            String state,
            String country,
            Long id);

    List<City> findByActiveTrueOrderByNameAsc();

    List<City> findByNameContainingIgnoreCaseOrderByNameAsc(String name);

}
