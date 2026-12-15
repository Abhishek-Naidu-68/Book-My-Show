
package com.abhi_project.book_my_show.seat.entity;

import com.abhi_project.book_my_show.common.entity.BaseEntity;
import com.abhi_project.book_my_show.screen.entity.Screen;
import com.abhi_project.book_my_show.seat.enums.SeatType;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(
    name = "seats",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_seat_screen_row_number",
            columnNames = {
                "screen_id",
                "row_label",
                "seat_number"
            }
        )
    }
)
public class Seat extends BaseEntity {

    @Column(name = "row_label", nullable = false, length = 10)
    private String rowLabel;

    @Column(name = "seat_number", nullable = false)
    private Integer seatNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = "seat_type", nullable = false, length = 20)
    private SeatType seatType;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
        name = "screen_id",
        nullable = false,
        foreignKey = @ForeignKey(name = "fk_seat_screen")
    )
    private Screen screen;

    @Column(nullable = false)
    private boolean active = true;

    protected Seat() {
    }

    public Seat(
            String rowLabel,
            Integer seatNumber,
            SeatType seatType,
            Screen screen) {

        this.rowLabel = rowLabel;
        this.seatNumber = seatNumber;
        this.seatType = seatType;
        this.screen = screen;
    }

    public String getRowLabel() {
        return rowLabel;
    }

    public Integer getSeatNumber() {
        return seatNumber;
    }

    public SeatType getSeatType() {
        return seatType;
    }

    public void setSeatType(SeatType seatType) {
        this.seatType = seatType;
    }

    public Screen getScreen() {
        return screen;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public String getSeatLabel() {
        return rowLabel + seatNumber;
    }
}
