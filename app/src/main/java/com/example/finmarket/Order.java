package com.example.finmarket;

import com.google.firebase.firestore.Exclude;
import java.io.Serializable;
import java.util.List;

public class Order implements Serializable {
    private String id; // Firestore Doc ID
    private String userId;
    private String userName;
    private String address;
    private String phone;
    private List<CartItem> items;
    private double totalAmount;
    private String status; // PENDING, CONFIRMED, DELIVERED, CANCELLED
    private long timestamp;
    private String paymentMethod; // "COD" hoặc "BANK_TRANSFER"

    public Order() {}

    public Order(String userId, String userName, String address, String phone, List<CartItem> items, double totalAmount, String status, long timestamp, String paymentMethod) {
        this.userId = userId;
        this.userName = userName;
        this.address = address;
        this.phone = phone;
        this.items = items;
        this.totalAmount = totalAmount;
        this.status = status;
        this.timestamp = timestamp;
        this.paymentMethod = paymentMethod;
    }

    @Exclude
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public List<CartItem> getItems() { return items; }
    public void setItems(List<CartItem> items) { this.items = items; }

    public double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }

    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }
}
