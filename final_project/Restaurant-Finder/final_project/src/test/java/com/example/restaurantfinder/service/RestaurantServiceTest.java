package com.example.restaurantfinder.service;

import com.example.restaurantfinder.model.RestaurantRecommendation;
import com.example.restaurantfinder.model.SavedRestaurant;
import com.example.restaurantfinder.model.SearchRequest;
import com.example.restaurantfinder.model.SearchResponse;
import com.google.cloud.datastore.Datastore;
import com.google.cloud.datastore.Entity;
import com.google.cloud.datastore.FullEntity;
import com.google.cloud.datastore.IncompleteKey;
import com.google.cloud.datastore.Key;
import com.google.cloud.datastore.KeyFactory;
import com.google.cloud.datastore.Query;
import com.google.cloud.datastore.QueryResults;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ai.chat.client.ChatClient;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RestaurantServiceTest {

    @Mock
    private ChatClient chatClient;

    @Mock
    private ChatClient.ChatClientRequestSpec requestSpec;

    @Mock
    private ChatClient.CallResponseSpec responseSpec;

    @Mock
    private Datastore datastore;

    private KeyFactory keyFactory;
    private RestaurantService restaurantService;

    @BeforeEach
    void setUp() {
        keyFactory = new KeyFactory("test-project");
        when(datastore.newKeyFactory()).thenReturn(keyFactory);
        restaurantService = new RestaurantService(chatClient, datastore);
    }

    @Test
    void findRestaurants_parsesStructuredJsonAndBuildsGoogleMapsUrl() {
        when(chatClient.prompt()).thenReturn(requestSpec);
        when(requestSpec.user(anyString())).thenReturn(requestSpec);
        when(requestSpec.call()).thenReturn(responseSpec);
        when(responseSpec.content()).thenReturn("""
                ```json
                [
                  {
                    "name": "Luciano's Italian Restaurant",
                    "priceRange": "$$",
                    "cuisine": "Italian",
                    "signatureDish": "Veal Parmigiana",
                    "address": "Clinton Township, MI"
                  }
                ]
                ```
                """);

        SearchRequest request = new SearchRequest();
        request.setLocation("Detroit, MI");
        request.setCuisine("Italian");
        request.setPriceRange("$$");

        SearchResponse response = restaurantService.findRestaurants(request);

        assertThat(response.getRestaurants()).hasSize(1);
        RestaurantRecommendation rec = response.getRestaurants().get(0);
        assertThat(rec.getName()).isEqualTo("Luciano's Italian Restaurant");
        assertThat(rec.getPriceRange()).isEqualTo("$$");
        assertThat(rec.getCuisine()).isEqualTo("Italian");
        assertThat(rec.getSignatureDish()).isEqualTo("Veal Parmigiana");
        assertThat(rec.getAddress()).isEqualTo("Clinton Township, MI");
        assertThat(rec.getMapsUrl())
                .startsWith("https://www.google.com/maps/search/?api=1&query=")
                .contains("Luciano")
                .contains("Clinton");

        ArgumentCaptor<String> promptCaptor = ArgumentCaptor.forClass(String.class);
        verify(requestSpec).user(promptCaptor.capture());
        assertThat(promptCaptor.getValue())
                .contains("Detroit, MI")
                .contains("Italian")
                .contains("$$");
    }

    @Test
    void findRestaurants_usesDefaultsAndFallsBackToRawTextWhenNonJson() {
        when(chatClient.prompt()).thenReturn(requestSpec);
        when(requestSpec.user(anyString())).thenReturn(requestSpec);
        when(requestSpec.call()).thenReturn(responseSpec);
        when(responseSpec.content()).thenReturn("Plain text recommendations");

        SearchRequest request = new SearchRequest();
        request.setLocation("   ");
        request.setCuisine(null);
        request.setPriceRange("");

        SearchResponse response = restaurantService.findRestaurants(request);

        assertThat(response.getRestaurants()).isEmpty();
        assertThat(response.getResults()).isEqualTo("Plain text recommendations");

        ArgumentCaptor<String> promptCaptor = ArgumentCaptor.forClass(String.class);
        verify(requestSpec).user(promptCaptor.capture());
        assertThat(promptCaptor.getValue())
                .contains("Fraser, MI")
                .contains("any type of food")
                .contains("any price range");
    }

    @Test
    void saveFavorite_persistsEntityAndSetsGeneratedId() {
        Key savedKey = Key.newBuilder("test-project", "SavedRestaurant", 42L).build();
        Entity savedEntity = Entity.newBuilder(savedKey)
                .set("name", "Green Lantern Lounge")
                .set("cuisine", "Pizza")
                .set("priceRange", "$$")
                .set("notes", "Pepperoni pizza")
                .build();
        when(datastore.add(any(FullEntity.class))).thenReturn(savedEntity);

        SavedRestaurant input = new SavedRestaurant("Green Lantern Lounge", "Pizza", "$$", "Pepperoni pizza");
        SavedRestaurant result = restaurantService.saveFavorite(input);

        assertThat(result.getId()).isEqualTo(42L);
        assertThat(result.getName()).isEqualTo("Green Lantern Lounge");

        @SuppressWarnings("unchecked")
        ArgumentCaptor<FullEntity<IncompleteKey>> entityCaptor = ArgumentCaptor.forClass(FullEntity.class);
        verify(datastore).add(entityCaptor.capture());
        FullEntity<IncompleteKey> captured = entityCaptor.getValue();
        assertThat(captured.getKey().getKind()).isEqualTo("SavedRestaurant");
        assertThat(captured.getString("name")).isEqualTo("Green Lantern Lounge");
        assertThat(captured.getString("cuisine")).isEqualTo("Pizza");
        assertThat(captured.getString("priceRange")).isEqualTo("$$");
        assertThat(captured.getString("notes")).isEqualTo("Pepperoni pizza");
    }

    @Test
    @SuppressWarnings("unchecked")
    void getAllFavorites_mapsEntitiesAndHandlesMissingOptionalFields() {
        Key key1 = Key.newBuilder("test-project", "SavedRestaurant", 1L).build();
        Entity entity1 = Entity.newBuilder(key1)
                .set("name", "Buddy's Pizza")
                .set("cuisine", "Detroit-style Pizza")
                .set("priceRange", "$$")
                .set("notes", "Original square pie")
                .build();

        Key key2 = Key.newBuilder("test-project", "SavedRestaurant", 2L).build();
        Entity entity2 = Entity.newBuilder(key2)
                .set("name", "Corner Cafe")
                .build();

        QueryResults<Entity> queryResults = mock(QueryResults.class);
        when(queryResults.hasNext()).thenReturn(true, true, false);
        when(queryResults.next()).thenReturn(entity1, entity2);
        when(datastore.run(any(Query.class))).thenReturn(queryResults);

        List<SavedRestaurant> favorites = restaurantService.getAllFavorites();

        assertThat(favorites).hasSize(2);
        assertThat(favorites.get(0).getId()).isEqualTo(1L);
        assertThat(favorites.get(0).getName()).isEqualTo("Buddy's Pizza");
        assertThat(favorites.get(0).getCuisine()).isEqualTo("Detroit-style Pizza");
        assertThat(favorites.get(0).getPriceRange()).isEqualTo("$$");
        assertThat(favorites.get(0).getNotes()).isEqualTo("Original square pie");

        assertThat(favorites.get(1).getId()).isEqualTo(2L);
        assertThat(favorites.get(1).getName()).isEqualTo("Corner Cafe");
        assertThat(favorites.get(1).getCuisine()).isEmpty();
        assertThat(favorites.get(1).getPriceRange()).isEmpty();
        assertThat(favorites.get(1).getNotes()).isEmpty();
    }
}
