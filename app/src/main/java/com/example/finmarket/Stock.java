package com.example.finmarket;

import com.google.firebase.firestore.Exclude;
import java.io.Serializable;

public class Stock implements Serializable {
    private String id; // Document ID
    private String symbol;
    private String name;
    private double price;
    private double change;
    private int sectorId;

    public Stock() {}

    public Stock(String symbol, String name, double price, double change, int sectorId) {
        this.symbol = symbol;
        this.name = name;
        this.price = price;
        this.change = change;
        this.sectorId = sectorId;
    }

    @Exclude
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getSymbol() { return symbol; }
    public void setSymbol(String symbol) { this.symbol = symbol; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public double getChange() { return change; }
    public void setChange(double change) { this.change = change; }

    public int getSectorId() { return sectorId; }
    public void setSectorId(int sectorId) { this.sectorId = sectorId; }
}
