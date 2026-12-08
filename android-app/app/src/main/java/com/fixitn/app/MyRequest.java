
package com.fixitn.app;

public class MyRequest {
    private final int id;
    private final String category;
    private final String title;
    private final String description;
    private final String address;
    private final String status;      // open / booked / completed / cancelled
    private final String createdAt;

    public MyRequest(int id, String category, String title, String description,
                     String address, String status, String createdAt) {
        this.id = id;
        this.category = category;
        this.title = title;
        this.description = description;
        this.address = address;
        this.status = status;
        this.createdAt = createdAt;
    }

    public int getId() { return id; }
    public String getCategory() { return category; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getAddress() { return address; }
    public String getStatus() { return status; }
    public String getCreatedAt() { return createdAt; }
}
