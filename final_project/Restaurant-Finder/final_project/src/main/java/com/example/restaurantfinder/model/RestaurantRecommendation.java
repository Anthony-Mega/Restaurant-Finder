package com.example.restaurantfinder.model;

/**
 * Structured recommendation returned from a restaurant search.
 */
public class RestaurantRecommendation {
    private String name;
    private String priceRange;
    private String cuisine;
    private String signatureDish;
    private String address;
    private String mapsUrl;

    public RestaurantRecommendation() {}

    public RestaurantRecommendation(
            String name,
            String priceRange,
            String cuisine,
            String signatureDish,
            String address,
            String mapsUrl) {
        this.name = name;
        this.priceRange = priceRange;
        this.cuisine = cuisine;
        this.signatureDish = signatureDish;
        this.address = address;
        this.mapsUrl = mapsUrl;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getPriceRange() { return priceRange; }
    public void setPriceRange(String priceRange) { this.priceRange = priceRange; }

    public String getCuisine() { return cuisine; }
    public void setCuisine(String cuisine) { this.cuisine = cuisine; }

    public String getSignatureDish() { return signatureDish; }
    public void setSignatureDish(String signatureDish) { this.signatureDish = signatureDish; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getMapsUrl() { return mapsUrl; }
    public void setMapsUrl(String mapsUrl) { this.mapsUrl = mapsUrl; }
}
