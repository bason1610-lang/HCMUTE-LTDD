package com.example.finmarket;

import com.google.firebase.firestore.Exclude;
import java.io.Serializable;

public class Category implements Serializable {
    private String id;
    private int categoryId;
    private String name;

    public Category() {}

    public Category(int categoryId, String name) {
        this.categoryId = categoryId;
        this.name = name;
    }

    @Exclude
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public int getCategoryId() { return categoryId; }
    public void setCategoryId(int categoryId) { this.categoryId = categoryId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    @Override
    public String toString() {
        return name;
    }
}
