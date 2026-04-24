package com.example.finmarket;

import java.io.Serializable;

public class Review implements Serializable {
    private String id;
    private String userId;
    private String userName;
    private String productId;
    private String comment;
    private float rating;
    private long timestamp;

    public Review() {
    }

    public Review(String userId, String userName, String productId, String comment, float rating, long timestamp) {
        this.userId = userId;
        this.userName = userName;
        this.productId = productId;
        this.comment = comment;
        this.rating = rating;
        this.timestamp = timestamp;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }
    public String getProductId() { return productId; }
    public void setProductId(String productId) { this.productId = productId; }
    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }
    public float getRating() { return rating; }
    public void setRating(float rating) { this.rating = rating; }
    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
}
