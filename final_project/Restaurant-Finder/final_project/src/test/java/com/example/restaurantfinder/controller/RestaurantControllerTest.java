package com.example.restaurantfinder.controller;

import com.example.restaurantfinder.model.RestaurantRecommendation;
import com.example.restaurantfinder.model.SavedRestaurant;
import com.example.restaurantfinder.model.SearchRequest;
import com.example.restaurantfinder.model.SearchResponse;
import com.example.restaurantfinder.service.RestaurantService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(RestaurantController.class)
class RestaurantControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private RestaurantService restaurantService;

    @Test
    void searchRestaurants_returnsStructuredRecommendationsWithMapsUrl() throws Exception {
        RestaurantRecommendation rec = new RestaurantRecommendation(
                "Loui's Pizza",
                "$$",
                "Pizza",
                "Antipasto & Deep Dish",
                "Hazel Park, MI",
                "https://www.google.com/maps/search/?api=1&query=Loui%27s+Pizza+Hazel+Park%2C+MI"
        );
        when(restaurantService.findRestaurants(any(SearchRequest.class)))
                .thenReturn(new SearchResponse(List.of(rec), ""));

        mockMvc.perform(post("/api/restaurants/search")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"location":"Fraser, MI","cuisine":"Pizza","priceRange":"$$"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.restaurants[0].name").value("Loui's Pizza"))
                .andExpect(jsonPath("$.restaurants[0].priceRange").value("$$"))
                .andExpect(jsonPath("$.restaurants[0].cuisine").value("Pizza"))
                .andExpect(jsonPath("$.restaurants[0].signatureDish").value("Antipasto & Deep Dish"))
                .andExpect(jsonPath("$.restaurants[0].address").value("Hazel Park, MI"))
                .andExpect(jsonPath("$.restaurants[0].mapsUrl")
                        .value("https://www.google.com/maps/search/?api=1&query=Loui%27s+Pizza+Hazel+Park%2C+MI"));
    }

    @Test
    void searchRestaurants_returnsEmptyListAndFallbackResultsWhenNoStructuredItems() throws Exception {
        when(restaurantService.findRestaurants(any(SearchRequest.class)))
                .thenReturn(new SearchResponse(List.of(), "No structured results"));

        mockMvc.perform(post("/api/restaurants/search")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"location":"Fraser, MI"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.restaurants").isEmpty())
                .andExpect(jsonPath("$.results").value("No structured results"));
    }

    @Test
    void saveFavorite_returnsSavedRestaurant() throws Exception {
        SavedRestaurant saved = new SavedRestaurant("Green Lantern Lounge", "Pizza", "$$", "Pepperoni");
        saved.setId(101L);
        when(restaurantService.saveFavorite(any(SavedRestaurant.class))).thenReturn(saved);

        mockMvc.perform(post("/api/restaurants/favorites")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Green Lantern Lounge","cuisine":"Pizza","priceRange":"$$","notes":"Pepperoni"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(101))
                .andExpect(jsonPath("$.name").value("Green Lantern Lounge"))
                .andExpect(jsonPath("$.cuisine").value("Pizza"))
                .andExpect(jsonPath("$.priceRange").value("$$"))
                .andExpect(jsonPath("$.notes").value("Pepperoni"));
    }

    @Test
    void getFavorites_returnsSavedList() throws Exception {
        SavedRestaurant item = new SavedRestaurant("Buddy's Pizza", "Pizza", "$$", "Square crust");
        item.setId(5L);
        when(restaurantService.getAllFavorites()).thenReturn(List.of(item));

        mockMvc.perform(get("/api/restaurants/favorites"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(5))
                .andExpect(jsonPath("$[0].name").value("Buddy's Pizza"))
                .andExpect(jsonPath("$[0].cuisine").value("Pizza"));
    }
}
