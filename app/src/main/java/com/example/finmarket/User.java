package com.example.finmarket;

public class User {
    private String uid;
    private String fullName;
    private String email;
    private String phoneNumber;
    private String role; // "admin" hoặc "user"
    private String address;
    private double totalSpent; // Tổng tiền đã mua hàng thành công

    public User() {}

    public User(String uid, String fullName, String email, String phoneNumber, String role) {
        this.uid = uid;
        this.fullName = fullName;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.role = role;
        this.address = "";
        this.totalSpent = 0;
    }

    public String getUid() { return uid; }
    public void setUid(String uid) { this.uid = uid; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public double getTotalSpent() { return totalSpent; }
    public void setTotalSpent(double totalSpent) { this.totalSpent = totalSpent; }

    public String getLoyaltyLevel() {
        if (totalSpent >= 150000000) return "Kim cương";
        if (totalSpent >= 100000000) return "Vàng";
        if (totalSpent >= 30000000) return "Bạc";
        return "Thường";
    }
}
