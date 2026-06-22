package com.artvista.models;

import com.google.gson.annotations.SerializedName;

public class User {
    @SerializedName("_id")
    private String user_id;
    private String name;
    private String email;
    private String user_type; // "artist" or "buyer"
    private String phone;
    private String bio;
    private String profile_image;
    private String token;
    private int artworks_count;
    private int orders_count;

    public User() {
    }

    // Getters and Setters
    public String getUser_id() { return user_id; }
    public void setUser_id(String user_id) { this.user_id = user_id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getUser_type() { return user_type; }
    public void setUser_type(String user_type) { this.user_type = user_type; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getBio() { return bio; }
    public void setBio(String bio) { this.bio = bio; }

    public String getProfile_image() { return profile_image; }
    public void setProfile_image(String profile_image) { this.profile_image = profile_image; }

    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }

    public int getArtworks_count() { return artworks_count; }
    public void setArtworks_count(int artworks_count) { this.artworks_count = artworks_count; }

    public int getOrders_count() { return orders_count; }
    public void setOrders_count(int orders_count) { this.orders_count = orders_count; }
}
