
package com.fixitn.app;

public class Review {
    private final int id;
    private final String clientName;
    private final int rating;
    private final String comment;
    private final String createdAt;

    public Review(int id, String clientName, int rating,
                  String comment, String createdAt) {
        this.id = id;
        this.clientName = clientName;
        this.rating = rating;
        this.comment = comment;
        this.createdAt = createdAt;
    }

    public int getId() {
        return id;
    }

    public String getClientName() {
        return clientName;
    }

    public int getRating() {
        return rating;
    }

    public String getComment() {
        return comment;
    }

    public String getCreatedAt() {
        return createdAt;
    }
}
