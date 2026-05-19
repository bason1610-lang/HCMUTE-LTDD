package com.example.finmarket;

import com.google.firebase.firestore.Exclude;
import java.io.Serializable;

public class Product implements Serializable {
    private String id;
    private String name;
    private String material;
    private double price;
    private String description;
    private int categoryId;
    private String imageUrl;
    private int soldCount; // Số lượng đã bán
    private int stockQuantity; // Số lượng tồn kho

    public Product() {}

    public Product(String name, String material, double price, String description, int categoryId, String imageUrl) {
        this.name = name;
        this.material = material;
        this.price = price;
        this.description = description;
        this.categoryId = categoryId;
        this.imageUrl = imageUrl;
        this.soldCount = 0;
        this.stockQuantity = 50; // Mặc định là 50
    }

    @Exclude
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getMaterial() { return material; }
    public void setMaterial(String material) { this.material = material; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public int getCategoryId() { return categoryId; }
    public void setCategoryId(int categoryId) { this.categoryId = categoryId; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public int getSoldCount() { return soldCount; }
    public void setSoldCount(int soldCount) { this.soldCount = soldCount; }

    public int getStockQuantity() { return stockQuantity; }
    public void setStockQuantity(int stockQuantity) { this.stockQuantity = stockQuantity; }
}
