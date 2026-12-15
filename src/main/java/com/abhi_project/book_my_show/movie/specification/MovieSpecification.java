
package com.abhi_project.book_my_show.movie.specification;

import java.time.LocalDate;
import java.util.Locale;

import org.springframework.data.jpa.domain.Specification;

import com.abhi_project.book_my_show.movie.entity.Movie;
import com.abhi_project.book_my_show.movie.enums.Certificate;
import com.abhi_project.book_my_show.movie.enums.Genre;

public final class MovieSpecification {

    private MovieSpecification() {
    }

    public static Specification<Movie> hasTitle(String title) {

        if (title == null || title.isBlank()) {
            return Specification.unrestricted();
        }

        String pattern = title.strip()
                .toLowerCase(Locale.ROOT)
                .replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");

        return (root, query, cb) ->
                cb.like(
                        cb.lower(root.<String>get("title")),
                        "%" + pattern + "%",
                        '\\'
                );
    }

    public static Specification<Movie> hasLanguage(String language) {

        if (language == null || language.isBlank()) {
            return Specification.unrestricted();
        }

        return (root, query, cb) ->
                cb.equal(
                        cb.lower(root.<String>get("language")),
                        language.strip().toLowerCase(Locale.ROOT)
                );
    }

    public static Specification<Movie> hasGenre(Genre genre) {

        if (genre == null) {
            return Specification.unrestricted();
        }

        return (root, query, cb) ->
                cb.equal(root.get("genre"), genre);
    }

    public static Specification<Movie> hasCertificate(
            Certificate certificate) {

        if (certificate == null) {
            return Specification.unrestricted();
        }

        return (root, query, cb) ->
                cb.equal(root.get("certificate"), certificate);
    }

    public static Specification<Movie> releasedFrom(LocalDate fromDate) {

        if (fromDate == null) {
            return Specification.unrestricted();
        }

        return (root, query, cb) ->
                cb.greaterThanOrEqualTo(
                        root.<LocalDate>get("releaseDate"),
                        fromDate
                );
    }

    public static Specification<Movie> releasedUntil(LocalDate toDate) {

        if (toDate == null) {
            return Specification.unrestricted();
        }

        return (root, query, cb) ->
                cb.lessThanOrEqualTo(
                        root.<LocalDate>get("releaseDate"),
                        toDate
                );
    }

    public static Specification<Movie> isActive(Boolean active) {

        if (active == null) {
            return Specification.unrestricted();
        }

        return (root, query, cb) ->
                cb.equal(root.get("active"), active);
    }
}
