
package com.abhi_project.book_my_show.theater.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.abhi_project.book_my_show.theater.entity.Theatre;

@Repository
public interface TheatreRepository extends JpaRepository<Theatre, Long> {

    boolean existsByNameIgnoreCaseAndAddressIgnoreCaseAndCity_Id(
            String name, String address, Long cityId);

    boolean existsByNameIgnoreCaseAndAddressIgnoreCaseAndCity_IdAndIdNot(
            String name, String address, Long cityId, Long id);

    @Override
    @EntityGraph(attributePaths = {"city"})
    Page<Theatre> findAll(Pageable pageable);

    @EntityGraph(attributePaths = {"city"})
    Page<Theatre> findByCity_Id(
            Long cityId, Pageable pageable);

    @EntityGraph(attributePaths = {"city"})
    Page<Theatre> findByActiveTrueAndCity_ActiveTrue(
            Pageable pageable);

    @EntityGraph(attributePaths = {"city"})
    Page<Theatre> findByCity_IdAndActiveTrueAndCity_ActiveTrue(
            Long cityId, Pageable pageable);

    @EntityGraph(attributePaths = {"city"})
    Page<Theatre> findByNameContainingIgnoreCase(
            String name, Pageable pageable);
}
