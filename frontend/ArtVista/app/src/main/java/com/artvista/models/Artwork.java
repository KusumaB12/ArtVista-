package com.artvista.models;

import java.util.List;

public class Artwork {
    private String _id;
    private String artist_id;
    private String title;
    private String description;
    private String category;
    private double price;
    private String[] image_urls;
    private String dimensions;
    private String medium;
    private String created_at;
    private String updated_at;
    private boolean is_available;
    private int view_count;
    private int likes;
    private List<String> liked_by; // Added to support Like/Unlike logic
    private ArtistInfo artist_info;

    public Artwork() {
    }

    // Getters and Setters
    public String get_id() { return _id; }
    public void set_id(String _id) { this._id = _id; }

    public String getArtist_id() { return artist_id; }
    public void setArtist_id(String artist_id) { this.artist_id = artist_id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public String[] getImage_urls() { return image_urls; }
    public void setImage_urls(String[] image_urls) { this.image_urls = image_urls; }

    public String getDimensions() { return dimensions; }
    public void setDimensions(String dimensions) { this.dimensions = dimensions; }

    public String getMedium() { return medium; }
    public void setMedium(String medium) { this.medium = medium; }

    public String getCreated_at() { return created_at; }
    public void setCreated_at(String created_at) { this.created_at = created_at; }

    public String getUpdated_at() { return updated_at; }
    public void setUpdated_at(String updated_at) { this.updated_at = updated_at; }

    public boolean isIs_available() { return is_available; }
    public void setIs_available(boolean is_available) { this.is_available = is_available; }

    public int getView_count() { return view_count; }
    public void setView_count(int view_count) { this.view_count = view_count; }

    public int getLikes() { return likes; }
    public void setLikes(int likes) { this.likes = likes; }

    public List<String> getLiked_by() { return liked_by; }
    public void setLiked_by(List<String> liked_by) { this.liked_by = liked_by; }

    public ArtistInfo getArtist_info() { return artist_info; }
    public void setArtist_info(ArtistInfo artist_info) { this.artist_info = artist_info; }

    public static class ArtistInfo {
        private String artist_id;
        private String name;
        private String bio;
        private String profile_image;

        public ArtistInfo() {}

        public String getArtist_id() { return artist_id; }
        public void setArtist_id(String artist_id) { this.artist_id = artist_id; }

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public String getBio() { return bio; }
        public void setBio(String bio) { this.bio = bio; }

        public String getProfile_image() { return profile_image; }
        public void setProfile_image(String profile_image) { this.profile_image = profile_image; }
    }
}
