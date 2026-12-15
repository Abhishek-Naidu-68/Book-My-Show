
package com.abhi_project.book_my_show.screen.entity;

import com.abhi_project.book_my_show.common.entity.BaseEntity;
import com.abhi_project.book_my_show.screen.enums.ScreenType;
import com.abhi_project.book_my_show.theater.entity.Theatre;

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
    name = "screens",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_screen_name_theatre",
            columnNames = {"name", "theatre_id"}
        )
    }
)
public class Screen extends BaseEntity {

    @Column(nullable = false, length = 100)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "screen_type", nullable = false, length = 30)
    private ScreenType screenType;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
        name = "theatre_id",
        nullable = false,
        foreignKey = @ForeignKey(name = "fk_screen_theatre")
    )
    private Theatre theatre;

    @Column(nullable = false)
    private boolean active = true;

    protected Screen() {
    }

    public Screen(
            String name,
            ScreenType screenType,
            Theatre theatre) {

        this.name = name;
        this.screenType = screenType;
        this.theatre = theatre;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public ScreenType getScreenType() {
        return screenType;
    }

    public void setScreenType(ScreenType screenType) {
        this.screenType = screenType;
    }

    public Theatre getTheatre() {
        return theatre;
    }

    public void setTheatre(Theatre theatre) {
        this.theatre = theatre;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
