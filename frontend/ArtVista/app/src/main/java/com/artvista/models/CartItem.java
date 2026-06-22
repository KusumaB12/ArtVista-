package com.artvista.models;

public class CartItem {
    private String artwork_id;
    private String title;
    private double price;
    private int quantity;
    private String image_url;
    private String artist_id;
    private boolean is_available;

    public CartItem() {}

    public String getArtwork_id() { return artwork_id; }
    public String getTitle() { return title; }
    public double getPrice() { return price; }
    public int getQuantity() { return quantity; }
    public String getImage_url() { return image_url; }
    public String getArtist_id() { return artist_id; }
    public boolean isIs_available() { return is_available; }
}
