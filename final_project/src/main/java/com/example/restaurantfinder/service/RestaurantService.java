package com.example.restaurantfinder.service;

import com.example.restaurantfinder.model.SavedRestaurant;
import com.example.restaurantfinder.model.SearchRequest;
import com.example.restaurantfinder.repository.RestaurantRepository;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class RestaurantService {

    private final ChatClient chatClient;
    private final RestaurantRepository restaurantRepository;

    public RestaurantService(ChatClient.Builder chatClientBuilder, RestaurantRepository restaurantRepository) {
        this.chatClient = chatClientBuilder.build();
        this.restaurantRepository = restaurantRepository;
    }

    public String findRestaurants(SearchRequest request) {
        String location = (request.getLocation() == null || request.getLocation().isBlank())
                ? "Fraser, MI" : request.getLocation();
        String cuisine = (request.getCuisine() == null || request.getCuisine().isBlank())
                ? "any type of food" : request.getCuisine();
        String price = (request.getPriceRange() == null || request.getPriceRange().isBlank())
                ? "any price range" : request.getPriceRange();

        String prompt = String.format(
            "Recommend 5 real local restaurants in or near %s serving %s within a %s budget. " +
            "For each restaurant, format the response clearly with:\n" +
            "- Restaurant Name\n" +
            "- Price Tier ($ to $$$$)\n" +
            "- Cuisine Type & Signature Dish\n" +
            "- Neighborhood / Address area\n" +
            "Keep the formatting clean and easy to read.",
            location, cuisine, price
        );

        return chatClient.prompt()
                .user(prompt)
                .call()
                .content();
    }

    public SavedRestaurant saveFavorite(SavedRestaurant restaurant) {
        return restaurantRepository.save(restaurant);
    }

    public List<SavedRestaurant> getAllFavorites() {
        List<SavedRestaurant> list = new ArrayList<>();
        restaurantRepository.findAll().forEach(list::add);
        return list;
    }
}
