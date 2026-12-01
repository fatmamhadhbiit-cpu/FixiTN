package com.fixitn.app;

public class ProviderInfo {
    private final int id;
    private final String name;
    private final String city;
    private final String description;
    private final int experience;      // -1 si non renseigné
    private final double rating;       // -1 si aucun avis
    private final int reviewsCount;

    public ProviderInfo(int id, String name, String city, String description,
                        int experience, double rating, int reviewsCount) {
        this.id = id;
        this.name = name;
        this.city = city;
        this.description = description;
        this.experience = experience;
        this.rating = rating;
        this.reviewsCount = reviewsCount;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getCity() { return city; }
    public String getDescription() { return description; }
    public int getExperience() { return experience; }
    public double getRating() { return rating; }
    public int getReviewsCount() { return reviewsCount; }
}