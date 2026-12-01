package com.fixitn.app;

public class ClientOffer {
    private final int offerId;
    private final int requestId;
    private final String requestTitle;
    private final String providerName;
    private final double price;
    private final String message;
    private final String status;      // pending / accepted / rejected
    private final String createdAt;

    public ClientOffer(int offerId, int requestId, String requestTitle, String providerName,
                       double price, String message, String status, String createdAt) {
        this.offerId = offerId;
        this.requestId = requestId;
        this.requestTitle = requestTitle;
        this.providerName = providerName;
        this.price = price;
        this.message = message;
        this.status = status;
        this.createdAt = createdAt;
    }

    public int getOfferId() { return offerId; }
    public int getRequestId() { return requestId; }
    public String getRequestTitle() { return requestTitle; }
    public String getProviderName() { return providerName; }
    public double getPrice() { return price; }
    public String getMessage() { return message; }
    public String getStatus() { return status; }
    public String getCreatedAt() { return createdAt; }
}