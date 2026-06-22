# ArtVista API Documentation

## Base URL
- **Development**: `http://localhost:5000`
- **Production**: `https://api.artvista.com`

## Response Format

All API responses follow this standard format:

### Success Response
```json
{
  "success": true,
  "message": "Operation successful",
  "data": {}
}
```

### Error Response
```json
{
  "success": false,
  "message": "Error description",
  "error": ["Error detail 1", "Error detail 2"]
}
```

## Authentication

All protected endpoints require JWT token in the Authorization header:
```
Authorization: Bearer <token>
```

## Endpoints

### Authentication

#### Register User
**POST** `/api/auth/register`

Create a new user account.

**Request Body:**
```json
{
  "name": "John Doe",
  "email": "john@example.com",
  "password": "SecurePass123",
  "user_type": "artist",
  "phone": "+1234567890",
  "bio": "Professional Artist"
}
```

**Parameters:**
- `name` (string, required): User's full name
- `email` (string, required): User's email address
- `password` (string, required): Password (min 8 chars, must include uppercase and digit)
- `user_type` (string, required): "artist" or "buyer"
- `phone` (string, optional): User's phone number
- `bio` (string, optional): User biography

**Response:**
```json
{
  "success": true,
  "message": "User registered successfully",
  "data": {
    "user_id": "60d5ec4f1c4c5d0023d8f1a",
    "name": "John Doe",
    "email": "john@example.com",
    "user_type": "artist",
    "token": "eyJhbGc..."
  }
}
```

---

#### Login User
**POST** `/api/auth/login`

Authenticate user and retrieve JWT token.

**Request Body:**
```json
{
  "email": "john@example.com",
  "password": "SecurePass123"
}
```

---

### Artworks

#### Get All Artworks
**GET** `/api/artworks`

Retrieve paginated list of artworks with optional filtering.

**Query Parameters:**
- `page` (integer, default: 1): Page number
- `limit` (integer, default: 12): Items per page
- `category` (string, optional): Filter by category
- `min_price` (float, optional): Minimum price filter
- `max_price` (float, optional): Maximum price filter
- `search` (string, optional): Search in title and description

---

#### Upload Artwork (Artist Only)
**POST** `/api/artworks`

Upload a new artwork with images.

**Headers:**
```
Authorization: Bearer <token>
Content-Type: multipart/form-data
```

**Form Data:**
- `title` (string, required): Artwork title
- `description` (string, required): Artwork description
- `category` (string, required): Artwork category
- `price` (float, required): Artwork price
- `images` (file[], required): Image files

---

### Shopping Cart (Buyer Only)

#### Get Cart
**GET** `/api/cart`

Retrieve current user's shopping cart.

**Headers:**
```
Authorization: Bearer <token>
```

**Response:**
```json
{
  "success": true,
  "message": "Cart retrieved successfully",
  "data": {
    "items": [
      {
        "artwork_id": "...",
        "title": "Sunset",
        "price": 299.99,
        "quantity": 1,
        "image_url": "..."
      }
    ],
    "total_price": 299.99,
    "total_items": 1
  }
}
```

#### Add to Cart
**POST** `/api/cart/add`

Add an artwork to the shopping cart.

**Request Body:**
```json
{
  "artwork_id": "60d5ec4f1c4c5d0023d8f1a",
  "quantity": 1
}
```

#### Clear Cart
**DELETE** `/api/cart/clear`

Clear all items from the cart.

---

### Orders

#### Create Order (Buyer Only)
**POST** `/api/orders`

Create a new order. Clears the cart upon success.

**Request Body:**
```json
{
  "items": [
    {
      "artwork_id": "60d5ec4f1c4c5d0023d8f1a",
      "quantity": 1
    }
  ],
  "shipping_address": {
    "street": "123 Main St",
    "city": "NY",
    "state": "NY",
    "postal_code": "10001",
    "country": "USA"
  },
  "payment_method": "credit_card"
}
```

---

#### Update Order Status (Artist Only)
**PUT** `/api/orders/{order_id}/status`

Update the status of an order.

**Valid Statuses:** `processing`, `shipped`, `delivered`, `cancelled`.

---

### User Profiles

#### Get Profile
**GET** `/api/users/profile` (Auth Required) or **GET** `/api/users/{user_id}` (Public)

#### Update Profile
**PUT** `/api/users/profile`

Update name, bio, or profile image.

---

### Categories

#### Get Categories
**GET** `/api/categories`

Retrieve list of all artwork categories.

---

## Error Codes

| Code | Status | Meaning |
|------|--------|---------|
| 200 | OK | Request successful |
| 201 | Created | Resource created successfully |
| 400 | Bad Request | Invalid request data |
| 401 | Unauthorized | Authentication failed |
| 403 | Forbidden | Access denied (wrong role) |
| 404 | Not Found | Resource not found |
| 500 | Server Error | Internal server error |
