package com.fixitn.app;

public class ProviderRequest {
    private final int requestId;
    private final String title;
    private final String description;
    private final String address;
    private final String createdAt;
    private String status;   // pending / offered / rejected

    public ProviderRequest(int requestId, String title, String description,
                           String address, String createdAt, String status) {
        this.requestId = requestId;
        this.title = title;
        this.description = description;
        this.address = address;
        this.createdAt = createdAt;
        this.status = status;
    }

    public int getRequestId() { return requestId; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getAddress() { return address; }
    public String getCreatedAt() { return createdAt; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}