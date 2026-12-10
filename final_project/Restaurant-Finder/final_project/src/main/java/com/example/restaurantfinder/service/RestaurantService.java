package com.example.restaurantfinder.service;

import com.example.restaurantfinder.model.RestaurantRecommendation;
import com.example.restaurantfinder.model.SavedRestaurant;
import com.example.restaurantfinder.model.SearchRequest;
import com.example.restaurantfinder.model.SearchResponse;
import com.google.cloud.datastore.Datastore;
import com.google.cloud.datastore.DatastoreOptions;
import com.google.cloud.datastore.Entity;
import com.google.cloud.datastore.FullEntity;
import com.google.cloud.datastore.IncompleteKey;
import com.google.cloud.datastore.KeyFactory;
import com.google.cloud.datastore.Query;
import com.google.cloud.datastore.QueryResults;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import tools.jackson.core.JacksonException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

@Service
public class RestaurantService {

    private static final String MAPS_SEARCH_BASE = "https://www.google.com/maps/search/?api=1&query=";

    private final ChatClient chatClient;
    private final Datastore datastore;
    private final KeyFactory keyFactory;
    private final ObjectMapper objectMapper;

    @Autowired
    public RestaurantService(ChatClient.Builder chatClientBuilder) {
        this(chatClientBuilder.build(), DatastoreOptions.getDefaultInstance().getService());
    }

    RestaurantService(ChatClient chatClient, Datastore datastore) {
        this.chatClient = chatClient;
        this.datastore = datastore;
        this.keyFactory = datastore.newKeyFactory().setKind("SavedRestaurant");
        this.objectMapper = new ObjectMapper();
    }

    /**
     * Queries Gemini for local restaurant recommendations and returns structured items with Google Maps links.
     */
    public SearchResponse findRestaurants(SearchRequest request) {
        SearchRequest safeRequest = request != null ? request : new SearchRequest();
        String location = (safeRequest.getLocation() == null || safeRequest.getLocation().isBlank())
                ? "Fraser, MI" : safeRequest.getLocation().trim();
        String cuisine = (safeRequest.getCuisine() == null || safeRequest.getCuisine().isBlank())
                ? "any type of food" : safeRequest.getCuisine().trim();
        String price = (safeRequest.getPriceRange() == null || safeRequest.getPriceRange().isBlank())
                ? "any price range" : safeRequest.getPriceRange().trim();

        String prompt = String.format(
            "Recommend 5 real local restaurants in or near %s serving %s within a %s budget. " +
            "Return ONLY a valid JSON array (no markdown code fences, no extra prose) of 5 objects. " +
            "Each object must have exactly these string keys:%n" +
            "- \"name\": restaurant name%n" +
            "- \"priceRange\": price tier using $, $$, $$$, or $$$$%n" +
            "- \"cuisine\": cuisine type%n" +
            "- \"signatureDish\": notable signature dish or specialty%n" +
            "- \"address\": street or neighborhood and city/state (for Google Maps lookup)",
            location, cuisine, price
        );

        String rawContent = chatClient.prompt()
                .user(prompt)
                .call()
                .content();

        return parseRecommendations(rawContent, location);
    }

    private SearchResponse parseRecommendations(String rawContent, String fallbackLocation) {
        if (rawContent == null || rawContent.isBlank()) {
            return new SearchResponse(List.of(), "");
        }

        String jsonCandidate = extractJsonArray(rawContent);
        try {
            List<RestaurantRecommendation> parsed = objectMapper.readValue(
                    jsonCandidate,
                    new TypeReference<List<RestaurantRecommendation>>() {}
            );
            List<RestaurantRecommendation> enriched = new ArrayList<>(parsed.size());
            for (RestaurantRecommendation item : parsed) {
                if (item == null) {
                    continue;
                }
                if (item.getMapsUrl() == null || item.getMapsUrl().isBlank()) {
                    item.setMapsUrl(buildGoogleMapsUrl(item.getName(), item.getAddress(), fallbackLocation));
                }
                enriched.add(item);
            }
            return new SearchResponse(enriched, "");
        } catch (JacksonException ex) {
            return new SearchResponse(List.of(), rawContent);
        }
    }

    private static String extractJsonArray(String raw) {
        String trimmed = raw.trim();
        if (trimmed.startsWith("```")) {
            int firstNewline = trimmed.indexOf('\n');
            if (firstNewline >= 0) {
                trimmed = trimmed.substring(firstNewline + 1);
            }
            if (trimmed.endsWith("```")) {
                trimmed = trimmed.substring(0, trimmed.length() - 3);
            }
            trimmed = trimmed.trim();
        }
        int start = trimmed.indexOf('[');
        int end = trimmed.lastIndexOf(']');
        if (start >= 0 && end > start) {
            return trimmed.substring(start, end + 1);
        }
        return trimmed;
    }

    private static String buildGoogleMapsUrl(String name, String address, String fallbackLocation) {
        String safeName = name != null ? name.trim() : "";
        String safeAddress = (address != null && !address.isBlank()) ? address.trim() : fallbackLocation;
        String query = (safeName + " " + safeAddress).trim();
        return MAPS_SEARCH_BASE + URLEncoder.encode(query, StandardCharsets.UTF_8);
    }

    public SavedRestaurant saveFavorite(SavedRestaurant restaurant) {
        IncompleteKey incompleteKey = keyFactory.newKey();
        FullEntity<IncompleteKey> entity = FullEntity.newBuilder(incompleteKey)
                .set("name", restaurant.getName() != null ? restaurant.getName() : "")
                .set("cuisine", restaurant.getCuisine() != null ? restaurant.getCuisine() : "")
                .set("priceRange", restaurant.getPriceRange() != null ? restaurant.getPriceRange() : "")
                .set("notes", restaurant.getNotes() != null ? restaurant.getNotes() : "")
                .build();

        Entity saved = datastore.add(entity);
        restaurant.setId(saved.getKey().getId());
        return restaurant;
    }

    public List<SavedRestaurant> getAllFavorites() {
        Query<Entity> query = Query.newEntityQueryBuilder()
                .setKind("SavedRestaurant")
                .build();
        QueryResults<Entity> results = datastore.run(query);

        List<SavedRestaurant> list = new ArrayList<>();
        while (results.hasNext()) {
            Entity entity = results.next();
            SavedRestaurant r = new SavedRestaurant();
            r.setId(entity.getKey().getId());
            r.setName(entity.contains("name") ? entity.getString("name") : "");
            r.setCuisine(entity.contains("cuisine") ? entity.getString("cuisine") : "");
            r.setPriceRange(entity.contains("priceRange") ? entity.getString("priceRange") : "");
            r.setNotes(entity.contains("notes") ? entity.getString("notes") : "");
            list.add(r);
        }
        return list;
    }
}
