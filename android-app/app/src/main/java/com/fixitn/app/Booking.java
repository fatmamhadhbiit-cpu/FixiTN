package com.fixitn.app;

public class Booking {
    private final int id;
    private final String requestTitle;
    private final String otherName;      // prestataire (vue client) ou client (vue prestataire)
    private final double price;
    private final String scheduledDate;
    private final String address;
    private String status;               // confirmed / in_progress / completed / cancelled
    private int reviewRating = -1;       // -1 = pas d'avis, 0 = avis sans note connue, 1..5

    public Booking(int id, String requestTitle, String otherName, double price,
                   String scheduledDate, String address, String status) {
        this.id = id;
        this.requestTitle = requestTitle;
        this.otherName = otherName;
        this.price = price;
        this.scheduledDate = scheduledDate;
        this.address = address;
        this.status = status;
    }

    public int getId() { return id; }
    public String getRequestTitle() { return requestTitle; }
    public String getOtherName() { return otherName; }
    public double getPrice() { return price; }
    public String getScheduledDate() { return scheduledDate; }
    public String getAddress() { return address; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public int getReviewRating() { return reviewRating; }
    public void setReviewRating(int reviewRating) { this.reviewRating = reviewRating; }
}