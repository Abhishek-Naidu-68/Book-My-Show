
package com.abhi_project.book_my_show.show.entity;

import java.math.BigDecimal;
import java.time.Instant;

import com.abhi_project.book_my_show.common.entity.BaseEntity;
import com.abhi_project.book_my_show.movie.entity.Movie;
import com.abhi_project.book_my_show.screen.entity.Screen;
import com.abhi_project.book_my_show.show.enums.ShowStatus;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

@Entity
@Table(
    name = "shows",
    indexes = {
        @Index(
            name = "idx_show_screen_time",
            columnList = "screen_id,start_time,end_time"
        ),
        @Index(
            name = "idx_show_movie_start",
            columnList = "movie_id,start_time"
        ),
        @Index(
            name = "idx_show_status_start",
            columnList = "status,start_time"
        )
    }
)
public class Show extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
        name = "movie_id",
        nullable = false,
        foreignKey = @ForeignKey(name = "fk_show_movie")
    )
    private Movie movie;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
        name = "screen_id",
        nullable = false,
        foreignKey = @ForeignKey(name = "fk_show_screen")
    )
    private Screen screen;

    @Column(name = "start_time", nullable = false)
    private Instant startTime;

    @Column(name = "end_time", nullable = false)
    private Instant endTime;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ShowStatus status = ShowStatus.SCHEDULED;

    @Column(
        name = "silver_price",
        nullable = false,
        precision = 10,
        scale = 2
    )
    private BigDecimal silverPrice;

    @Column(
        name = "gold_price",
        nullable = false,
        precision = 10,
        scale = 2
    )
    private BigDecimal goldPrice;

    @Column(
        name = "platinum_price",
        nullable = false,
        precision = 10,
        scale = 2
    )
    private BigDecimal platinumPrice;

    @Version
    private Long version;

    protected Show() {
    }

    public Show(
            Movie movie,
            Screen screen,
            Instant startTime,
            Instant endTime,
            BigDecimal silverPrice,
            BigDecimal goldPrice,
            BigDecimal platinumPrice) {

        this.movie = movie;
        this.screen = screen;
        this.startTime = startTime;
        this.endTime = endTime;
        this.silverPrice = silverPrice;
        this.goldPrice = goldPrice;
        this.platinumPrice = platinumPrice;
    }

    public Movie getMovie() {
        return movie;
    }

    public Screen getScreen() {
        return screen;
    }

    public Instant getStartTime() {
        return startTime;
    }

    public void setStartTime(Instant startTime) {
        this.startTime = startTime;
    }

    public Instant getEndTime() {
        return endTime;
    }

    public void setEndTime(Instant endTime) {
        this.endTime = endTime;
    }

    public ShowStatus getStatus() {
        return status;
    }

    public void setStatus(ShowStatus status) {
        this.status = status;
    }

    public BigDecimal getSilverPrice() {
        return silverPrice;
    }

    public BigDecimal getGoldPrice() {
        return goldPrice;
    }

    public BigDecimal getPlatinumPrice() {
        return platinumPrice;
    }

    public Long getVersion() {
        return version;
    }
}
