package com.example.restaurantfinder.controller;

import com.example.restaurantfinder.model.SavedRestaurant;
import com.example.restaurantfinder.model.SearchRequest;
import com.example.restaurantfinder.service.RestaurantService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/restaurants")
public class RestaurantController {

    private final RestaurantService restaurantService;

    public RestaurantController(RestaurantService restaurantService) {
        this.restaurantService = restaurantService;
    }

    @PostMapping("/search")
    public ResponseEntity<Map<String, String>> searchRestaurants(@RequestBody SearchRequest request) {
        String recommendations = restaurantService.findRestaurants(request);
        return ResponseEntity.ok(Map.of("results", recommendations));
    }

    @PostMapping("/favorites")
    public ResponseEntity<SavedRestaurant> saveFavorite(@RequestBody SavedRestaurant restaurant) {
        return ResponseEntity.ok(restaurantService.saveFavorite(restaurant));
    }

    @GetMapping("/favorites")
    public ResponseEntity<List<SavedRestaurant>> getFavorites() {
        return ResponseEntity.ok(restaurantService.getAllFavorites());
    }
}
