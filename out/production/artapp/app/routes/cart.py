from flask import Blueprint, request
from bson import ObjectId
from db import db, CART_COLLECTION, ARTWORKS_COLLECTION
from app.utils.auth import token_required, buyer_required
from app.utils.helpers import ResponseUtils
from datetime import datetime

cart_bp = Blueprint('cart', __name__, url_prefix='/api/cart')

@cart_bp.route('', methods=['GET'])
@token_required
@buyer_required
def get_cart():
    """Get current user's cart"""
    try:
        buyer_id = ObjectId(request.user_id)
        cart_col = db.get_collection(CART_COLLECTION)
        artworks_col = db.get_collection(ARTWORKS_COLLECTION)
        
        cart = cart_col.find_one({"buyer_id": buyer_id})
        
        if not cart:
            return ResponseUtils.success_response(
                {'items': [], 'total_price': 0.0, 'total_items': 0},
                'Cart is empty', 200
            )
        
        hydrated_items = []
        total_price = 0.0
        
        for item in cart.get('items', []):
            artwork = artworks_col.find_one({"_id": ObjectId(item['artwork_id'])})
            if artwork:
                item_data = {
                    'artwork_id': str(artwork['_id']),
                    'title': artwork['title'],
                    'price': artwork['price'],
                    'quantity': item['quantity'],
                    'image_url': artwork['image_urls'][0] if artwork.get('image_urls') else None,
                    'artist_id': str(artwork['artist_id']),
                    'is_available': artwork.get('is_available', True)
                }
                hydrated_items.append(item_data)
                total_price += artwork['price'] * item['quantity']
        
        response_data = {
            'items': hydrated_items,
            'total_price': total_price,
            'total_items': len(hydrated_items)
        }
        
        return ResponseUtils.success_response(
            response_data,
            'Cart retrieved successfully', 200
        )
        
    except Exception as e:
        return ResponseUtils.error_response(str(e), 'Error retrieving cart', 500)

@cart_bp.route('/add', methods=['POST'])
@token_required
@buyer_required
def add_to_cart():
    """Add artwork to cart"""
    try:
        data = request.get_json()
        artwork_id_str = data.get('artwork_id')
        quantity = data.get('quantity', 1)
        
        if not artwork_id_str:
            return ResponseUtils.error_response('Artwork ID is required', 'Validation error', 400)
            
        buyer_id = ObjectId(request.user_id)
        cart_col = db.get_collection(CART_COLLECTION)
        artworks_col = db.get_collection(ARTWORKS_COLLECTION)
        
        artwork = artworks_col.find_one({"_id": ObjectId(artwork_id_str)})
        if not artwork:
            return ResponseUtils.error_response('Artwork not found', 'Not found', 404)
            
        cart = cart_col.find_one({"buyer_id": buyer_id})
        
        if not cart:
            new_cart = {
                "buyer_id": buyer_id,
                "items": [{"artwork_id": artwork_id_str, "quantity": quantity}],
                "created_at": datetime.utcnow(),
                "updated_at": datetime.utcnow()
            }
            cart_col.insert_one(new_cart)
        else:
            items = cart.get('items', [])
            item_exists = False
            for item in items:
                if item['artwork_id'] == artwork_id_str:
                    item['quantity'] += quantity
                    item_exists = True
                    break
            
            if not item_exists:
                items.append({"artwork_id": artwork_id_str, "quantity": quantity})
                
            cart_col.update_one(
                {"buyer_id": buyer_id},
                {"$set": {"items": items, "updated_at": datetime.utcnow()}}
            )
            
        return ResponseUtils.success_response(None, 'Item added to cart', 200)
        
    except Exception as e:
        return ResponseUtils.error_response(str(e), 'Error adding to cart', 500)

@cart_bp.route('/clear', methods=['DELETE'])
@token_required
@buyer_required
def clear_cart():
    """Clear current user's cart"""
    try:
        buyer_id = ObjectId(request.user_id)
        cart_col = db.get_collection(CART_COLLECTION)
        cart_col.delete_one({"buyer_id": buyer_id})
        return ResponseUtils.success_response(None, 'Cart cleared', 200)
    except Exception as e:
        return ResponseUtils.error_response(str(e), 'Error clearing cart', 500)
