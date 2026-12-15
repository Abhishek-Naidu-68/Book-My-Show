
package com.abhi_project.book_my_show.theater.entity;

import com.abhi_project.book_my_show.city.entity.City;
import com.abhi_project.book_my_show.common.entity.BaseEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(
    name = "theatres",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_theatre_name_address_city",
            columnNames = {"name", "address", "city_id"}
        )
    }
)
public class Theatre extends BaseEntity {

    @Column(nullable = false, length = 150)
    private String name;

    @Column(nullable = false, length = 500)
    private String address;

    @Column(name = "postal_code", nullable = false, length = 20)
    private String postalCode;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
        name = "city_id",
        nullable = false,
        foreignKey = @ForeignKey(name = "fk_theatre_city")
    )
    private City city;

    @Column(nullable = false)
    private boolean active = true;

    protected Theatre() {
    }

    public Theatre(
            String name,
            String address,
            String postalCode,
            City city) {

        this.name = name;
        this.address = address;
        this.postalCode = postalCode;
        this.city = city;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getPostalCode() {
        return postalCode;
    }

    public void setPostalCode(String postalCode) {
        this.postalCode = postalCode;
    }

    public City getCity() {
        return city;
    }

    public void setCity(City city) {
        this.city = city;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
