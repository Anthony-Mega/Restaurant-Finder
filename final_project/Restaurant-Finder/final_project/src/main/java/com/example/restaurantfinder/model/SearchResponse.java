package com.example.restaurantfinder.model;

import java.util.List;

/**
 * Response payload for restaurant search containing structured items and fallback text.
 */
public class SearchResponse {
    private final List<RestaurantRecommendation> restaurants;
    private final String results;

    public SearchResponse(List<RestaurantRecommendation> restaurants, String results) {
        this.restaurants = restaurants != null ? List.copyOf(restaurants) : List.of();
        this.results = results != null ? results : "";
    }

    public List<RestaurantRecommendation> getRestaurants() {
        return restaurants;
    }

    public String getResults() {
        return results;
    }
}
