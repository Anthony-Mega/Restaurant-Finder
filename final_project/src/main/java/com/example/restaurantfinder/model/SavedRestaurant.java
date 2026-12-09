package com.example.restaurantfinder.model;

import com.google.cloud.spring.data.datastore.core.mapping.Entity;
import org.springframework.data.annotation.Id;

@Entity(name = "SavedRestaurant")
public class SavedRestaurant {
    @Id
    private Long id;
    private String name;
    private String cuisine;
    private String priceRange;
    private String notes;

    public SavedRestaurant() {}

    public SavedRestaurant(String name, String cuisine, String priceRange, String notes) {
        this.name = name;
        this.cuisine = cuisine;
        this.priceRange = priceRange;
        this.notes = notes;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCuisine() { return cuisine; }
    public void setCuisine(String cuisine) { this.cuisine = cuisine; }

    public String getPriceRange() { return priceRange; }
    public void setPriceRange(String priceRange) { this.priceRange = priceRange; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}
