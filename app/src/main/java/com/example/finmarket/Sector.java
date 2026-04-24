package com.example.finmarket;

import com.google.firebase.firestore.Exclude;
import java.io.Serializable;

public class Sector implements Serializable {
    private String id; // Document ID from Firestore
    private int sectorId; // Numeric ID for filtering stocks
    private String name;

    public Sector() {}

    public Sector(int sectorId, String name) {
        this.sectorId = sectorId;
        this.name = name;
    }

    @Exclude
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public int getSectorId() { return sectorId; }
    public void setSectorId(int sectorId) { this.sectorId = sectorId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    @Override
    public String toString() {
        return name;
    }
}
