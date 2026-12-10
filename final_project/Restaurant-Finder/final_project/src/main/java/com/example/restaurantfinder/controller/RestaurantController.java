package com.example.restaurantfinder.controller;

import com.example.restaurantfinder.model.SavedRestaurant;
import com.example.restaurantfinder.model.SearchRequest;
import com.example.restaurantfinder.model.SearchResponse;
import com.example.restaurantfinder.service.RestaurantService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/restaurants")
public class RestaurantController {

    private final RestaurantService restaurantService;

    public RestaurantController(RestaurantService restaurantService) {
        this.restaurantService = restaurantService;
    }

    @PostMapping("/search")
    public ResponseEntity<SearchResponse> searchRestaurants(@RequestBody SearchRequest request) {
        return ResponseEntity.ok(restaurantService.findRestaurants(request));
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
