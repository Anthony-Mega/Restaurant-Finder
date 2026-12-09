package com.example.restaurantfinder.repository;

import com.example.restaurantfinder.model.SavedRestaurant;
import com.google.cloud.spring.data.datastore.repository.DatastoreRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RestaurantRepository extends DatastoreRepository<SavedRestaurant, Long> {
}
