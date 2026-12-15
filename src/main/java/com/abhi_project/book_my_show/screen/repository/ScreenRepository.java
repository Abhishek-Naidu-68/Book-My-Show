
package com.abhi_project.book_my_show.screen.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.abhi_project.book_my_show.screen.entity.Screen;
import com.abhi_project.book_my_show.screen.enums.ScreenType;

import jakarta.persistence.LockModeType;

@Repository
public interface ScreenRepository extends JpaRepository<Screen, Long> {

    boolean existsByNameIgnoreCaseAndTheatre_Id(
            String name,
            Long theatreId);

    boolean existsByNameIgnoreCaseAndTheatre_IdAndIdNot(
            String name,
            Long theatreId,
            Long id);

    @Override
    @EntityGraph(attributePaths = {
            "theatre",
            "theatre.city"
    })
    Page<Screen> findAll(Pageable pageable);

    @EntityGraph(attributePaths = {
            "theatre",
            "theatre.city"
    })
    Page<Screen> findByTheatre_Id(
            Long theatreId,
            Pageable pageable);

    @EntityGraph(attributePaths = {
            "theatre",
            "theatre.city"
    })
    Page<Screen> findByActiveTrueAndTheatre_ActiveTrueAndTheatre_City_ActiveTrue(
            Pageable pageable);

    @EntityGraph(attributePaths = {
            "theatre",
            "theatre.city"
    })
    Page<Screen> findByTheatre_IdAndActiveTrueAndTheatre_ActiveTrueAndTheatre_City_ActiveTrue(
            Long theatreId,
            Pageable pageable);

    @EntityGraph(attributePaths = {
            "theatre",
            "theatre.city"
    })
    Page<Screen> findByScreenType(
            ScreenType screenType,
            Pageable pageable);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM Screen s WHERE s.id = :screenId")
    Optional<Screen> findByIdForUpdate(
            @Param("screenId") Long screenId);
}
