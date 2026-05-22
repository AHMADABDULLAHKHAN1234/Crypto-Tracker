package com.example.cryptotracker;

import com.google.gson.annotations.SerializedName;

public class CryptoCurrency {
    @SerializedName("id")
    private String id;
    
    @SerializedName("symbol")
    private String symbol;
    
    @SerializedName("name")
    private String name;
    
    @SerializedName("image")
    private String image;
    
    @SerializedName("current_price")
    private double currentPrice;

    private boolean isFavorite;

    public String getId() { return id; }
    public String getSymbol() { return symbol; }
    public String getName() { return name; }
    public String getImage() { return image; }
    public double getCurrentPrice() { return currentPrice; }
    
    public boolean isFavorite() { return isFavorite; }
    public void setFavorite(boolean favorite) { isFavorite = favorite; }
}
