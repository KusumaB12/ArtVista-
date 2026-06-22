# ArtVista - Code Examples & Best Practices

This document provides developers with clear, actionable code snippets for the ArtVista platform.

## 🟢 Backend Code Examples (Python/Flask)

### 1. Authentication Flow
```python
# Registering a new artist
# POST /api/auth/register
{
  "name": "Jane Smith",
  "email": "jane@artgallery.com",
  "password": "ArtisticPass123",
  "user_type": "artist",
  "bio": "Contemporary digital artist"
}
```

### 2. Cart Management
```python
# Adding an item to the shopping cart
# POST /api/cart/add
{
  "artwork_id": "605dcf9a1c9d440000a1b2c3",
  "quantity": 1
}
```

### 3. Order Finalization
```python
# Creating an order from cart items
# POST /api/orders
{
  "items": [{"artwork_id": "...", "quantity": 1}],
  "shipping_address": {
    "street": "123 Art Way",
    "city": "Paris",
    "state": "IL",
    "postal_code": "75001",
    "country": "France"
  },
  "payment_method": "credit_card"
}
```

## 🔵 Frontend Code Examples (Android/Java)

### 1. Making an API Call with Retrofit
```java
// Adding to cart in ArtworkDetailActivity
private void addToCart(String artworkId) {
    CartRequest request = new CartRequest(artworkId, 1);
    String token = "Bearer " + SharedPreferencesManager.getInstance(this).getToken();
    
    RetrofitClient.getApiService().addToCart(token, request).enqueue(new Callback<ApiResponse<Void>>() {
        @Override
        public void onResponse(Call<ApiResponse<Void>> call, Response<ApiResponse<Void>> response) {
            if (response.isSuccessful()) {
                Toast.makeText(context, "Added to cart!", Toast.LENGTH_SHORT).show();
            }
        }
        @Override
        public void onFailure(Call<ApiResponse<Void>> call, Throwable t) {
            Log.e("API", "Error: " + t.getMessage());
        }
    });
}
```

### 2. Image Loading with Glide
```java
// Loading artwork images into a CardView
Glide.with(context)
    .load(artwork.getImage_urls()[0])
    .placeholder(R.drawable.ic_placeholder)
    .error(R.drawable.ic_error)
    .centerCrop()
    .into(holder.ivArtwork);
```

### 3. Persistent User Sessions
```java
// Saving the user's login token
SharedPreferencesManager.getInstance(context).saveToken(user.getToken());

// Checking if user is logged in
if (SharedPreferencesManager.getInstance(this).isLoggedIn()) {
    // Navigate to MainActivity
}
```

## 🟠 Database Best Practices (MongoDB)

### 1. Efficient Indexing
We use indexes to ensure the app stays fast even with thousands of artworks:
```python
artworks_col.create_index([("title", "text"), ("description", "text")]) # Search
artworks_col.create_index("category") # Category filtering
users_col.create_index("email", unique=True) # Unique emails
```

### 2. Data Integrity
Always use BSON ObjectIds for relations:
```python
order = {
    "buyer_id": ObjectId(user_id),
    "items": [{"artwork_id": ObjectId(aid), ...}]
}
```

## 🔴 Error Handling

### Standard Response Format
```json
{
  "success": false,
  "message": "Human-readable error message",
  "error": "technical_error_details"
}
```

---
**ArtVista v1.0** - Code Quality Guaranteed ✅
