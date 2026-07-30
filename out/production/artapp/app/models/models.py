from datetime import datetime, timezone
from bson import ObjectId

class User:
    """User Model for both Artists and Buyers"""
    
    ARTIST_TYPE = "artist"
    BUYER_TYPE = "buyer"
    
    @staticmethod
    def create_user(name, email, password_hash, user_type, phone=None, bio=None):
        """Create a new user document"""
        return {
            "_id": ObjectId(),
            "name": name,
            "email": email,
            "password": password_hash,
            "user_type": user_type,  # "artist" or "buyer"
            "phone": phone,
            "bio": bio,
            "profile_image": None,
            "created_at": datetime.now(timezone.utc),
            "updated_at": datetime.now(timezone.utc),
            "is_active": True,
            "is_verified": False,
            "verification_token": None
        }

class Artwork:
    """Artwork Model"""
    
    @staticmethod
    def create_artwork(artist_id, title, description, category, price, image_url=None):
        """Create a new artwork document"""
        return {
            "_id": ObjectId(),
            "artist_id": artist_id,
            "title": title,
            "description": description,
            "category": category,
            "price": float(price),
            "image_urls": [image_url] if image_url else [],
            "dimensions": None,  # e.g., "50x70 cm"
            "medium": None,  # e.g., "Oil on Canvas"
            "created_at": datetime.now(timezone.utc),
            "updated_at": datetime.now(timezone.utc),
            "is_available": True,
            "view_count": 0,
            "likes": 0,
            "liked_by": []
        }

class Order:
    """Order Model"""
    
    STATUS_PENDING = "pending"
    STATUS_PROCESSING = "processing"
    STATUS_SHIPPED = "shipped"
    STATUS_DELIVERED = "delivered"
    STATUS_CANCELLED = "cancelled"
    
    @staticmethod
    def create_order(buyer_id, items, total_price, shipping_address):
        """Create a new order document"""
        return {
            "_id": ObjectId(),
            "buyer_id": buyer_id,
            "items": items,  # List of {artwork_id, artist_id, price, quantity}
            "total_price": float(total_price),
            "shipping_address": shipping_address,
            "status": Order.STATUS_PENDING,
            "created_at": datetime.now(timezone.utc),
            "updated_at": datetime.now(timezone.utc),
            "payment_status": "pending",
            "payment_method": None,
            "tracking_number": None,
            "delivery_date": None,
            "notes": None
        }

class Cart:
    """Cart Model"""
    
    @staticmethod
    def create_cart(buyer_id):
        """Create a new cart document"""
        return {
            "_id": ObjectId(),
            "buyer_id": buyer_id,
            "items": [],  # List of {artwork_id, artist_id, price, quantity}
            "created_at": datetime.now(timezone.utc),
            "updated_at": datetime.now(timezone.utc),
            "total_items": 0,
            "total_price": 0.0
        }

class Category:
    """Category Model"""
    
    @staticmethod
    def create_category(name, description=None, icon_url=None):
        """Create a new category document"""
        return {
            "_id": ObjectId(),
            "name": name,
            "description": description,
            "icon_url": icon_url,
            "created_at": datetime.now(timezone.utc),
            "artwork_count": 0
        }
