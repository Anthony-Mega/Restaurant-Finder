package com.example.restaurantfinder.model;

public class SearchRequest {
    private String location;
    private String cuisine;
    private String priceRange; // e.g., "$", "$$", "$$$", "Any"

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getCuisine() { return cuisine; }
    public void setCuisine(String cuisine) { this.cuisine = cuisine; }

    public String getPriceRange() { return priceRange; }
    public void setPriceRange(String priceRange) { this.priceRange = priceRange; }
}
