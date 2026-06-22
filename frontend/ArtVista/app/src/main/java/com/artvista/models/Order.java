package com.artvista.models;

public class Order {
    private String _id;
    private String buyer_id;
    private OrderItem[] items;
    private double total_price;
    private String status;
    private String payment_status;
    private String created_at;
    private String updated_at;
    private ShippingAddress shipping_address;

    public Order() {
    }

    public String get_id() { return _id; }
    public void set_id(String _id) { this._id = _id; }

    public String getBuyer_id() { return buyer_id; }
    public void setBuyer_id(String buyer_id) { this.buyer_id = buyer_id; }

    public OrderItem[] getItems() { return items; }
    public void setItems(OrderItem[] items) { this.items = items; }

    public double getTotal_price() { return total_price; }
    public void setTotal_price(double total_price) { this.total_price = total_price; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getPayment_status() { return payment_status; }
    public void setPayment_status(String payment_status) { this.payment_status = payment_status; }

    public String getCreated_at() { return created_at; }
    public void setCreated_at(String created_at) { this.created_at = created_at; }

    public String getUpdated_at() { return updated_at; }
    public void setUpdated_at(String updated_at) { this.updated_at = updated_at; }

    public ShippingAddress getShipping_address() { return shipping_address; }
    public void setShipping_address(ShippingAddress shipping_address) { this.shipping_address = shipping_address; }

    // Inner class for order items
    public static class OrderItem {
        private String artwork_id;
        private String artist_id;
        private String title;
        private double price;
        private int quantity;
        private String image_url;

        public OrderItem() {}

        public String getArtwork_id() { return artwork_id; }
        public void setArtwork_id(String artwork_id) { this.artwork_id = artwork_id; }

        public String getArtist_id() { return artist_id; }
        public void setArtist_id(String artist_id) { this.artist_id = artist_id; }

        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }

        public double getPrice() { return price; }
        public void setPrice(double price) { this.price = price; }

        public int getQuantity() { return quantity; }
        public void setQuantity(int quantity) { this.quantity = quantity; }

        public String getImage_url() { return image_url; }
        public void setImage_url(String image_url) { this.image_url = image_url; }
    }

    // Inner class for shipping address
    public static class ShippingAddress {
        private String street;
        private String city;
        private String state;
        private String postal_code;
        private String country;

        public ShippingAddress() {}

        public String getStreet() { return street; }
        public void setStreet(String street) { this.street = street; }

        public String getCity() { return city; }
        public void setCity(String city) { this.city = city; }

        public String getState() { return state; }
        public void setState(String state) { this.state = state; }

        public String getPostal_code() { return postal_code; }
        public void setPostal_code(String postal_code) { this.postal_code = postal_code; }

        public String getCountry() { return country; }
        public void setCountry(String country) { this.country = country; }
    }
}
