
package com.abhi_project.book_my_show.movie.entity;

import java.time.LocalDate;

import com.abhi_project.book_my_show.common.entity.BaseEntity;
import com.abhi_project.book_my_show.movie.enums.Genre;
import com.abhi_project.book_my_show.movie.enums.Certificate;

import jakarta.persistence.*;

@Entity
@Table(name = "movies")
public class Movie extends BaseEntity {

    @Column(nullable = false, length = 200)
    private String title;

    @Lob
    @Column(nullable = false)
    private String description;

    @Column(name = "duration_minutes", nullable = false)
    private Integer durationMinutes;

    @Column(name = "release_date", nullable = false)
    private LocalDate releaseDate;

    @Column(nullable = false, length = 50)
    private String language;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private Genre genre;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Certificate certificate;

    @Column(name = "poster_url", length = 2048)
    private String posterUrl;

    @Column(name = "trailer_url", length = 2048)
    private String trailerUrl;

    @Column(nullable = false)
    private boolean active = true;

    protected Movie() {
    }

    public Movie(
            String title,
            String description,
            Integer durationMinutes,
            LocalDate releaseDate,
            String language,
            Genre genre,
            Certificate certificate,
            String posterUrl,
            String trailerUrl) {

        this.title = title;
        this.description = description;
        this.durationMinutes = durationMinutes;
        this.releaseDate = releaseDate;
        this.language = language;
        this.genre = genre;
        this.certificate = certificate;
        this.posterUrl = posterUrl;
        this.trailerUrl = trailerUrl;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getDurationMinutes() {
        return durationMinutes;
    }

    public void setDurationMinutes(Integer durationMinutes) {
        this.durationMinutes = durationMinutes;
    }

    public LocalDate getReleaseDate() {
        return releaseDate;
    }

    public void setReleaseDate(LocalDate releaseDate) {
        this.releaseDate = releaseDate;
    }

    public String getLanguage() {
        return language;
    }

    public void setLanguage(String language) {
        this.language = language;
    }

    public Genre getGenre() {
        return genre;
    }

    public void setGenre(Genre genre) {
        this.genre = genre;
    }

    public Certificate getCertificate() {
        return certificate;
    }

    public void setCertificate(Certificate certificate) {
        this.certificate = certificate;
    }

    public String getPosterUrl() {
        return posterUrl;
    }

    public void setPosterUrl(String posterUrl) {
        this.posterUrl = posterUrl;
    }

    public String getTrailerUrl() {
        return trailerUrl;
    }

    public void setTrailerUrl(String trailerUrl) {
        this.trailerUrl = trailerUrl;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}