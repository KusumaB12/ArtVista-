from flask import Blueprint, request
from bson import ObjectId
from db import db, USERS_COLLECTION, ARTWORKS_COLLECTION, ORDERS_COLLECTION
from app.models.models import User, Order
from app.utils.auth import AuthUtils, token_required, buyer_required
from app.utils.helpers import ResponseUtils
import datetime

orders_bp = Blueprint('orders', __name__, url_prefix='/api/orders')

@orders_bp.route('', methods=['POST'])
@token_required
@buyer_required
def create_order():
    """Create a new order after payment"""
    try:
        data = request.get_json()
        buyer_id = ObjectId(request.user_id)
        
        if not data or 'items' not in data or 'shipping_address' not in data:
            return ResponseUtils.error_response('Missing required fields', 'Validation error', 400)
        
        items = data['items']
        if not items:
            return ResponseUtils.error_response('Cart is empty', 'Validation error', 400)
        
        total_price = 0
        order_items = []
        artworks_col = db.get_collection(ARTWORKS_COLLECTION)
        
        for item in items:
            artwork = artworks_col.find_one({"_id": ObjectId(item['artwork_id'])})
            if not artwork or not artwork['is_available']:
                continue
                
            item_total = artwork['price'] * int(item.get('quantity', 1))
            total_price += item_total
            
            order_items.append({
                'artwork_id': str(artwork['_id']),
                'artist_id': str(artwork['artist_id']),
                'title': artwork['title'],
                'price': artwork['price'],
                'quantity': int(item.get('quantity', 1)),
                'image_url': artwork['image_urls'][0] if artwork['image_urls'] else None
            })
            
        # Add a flat shipping/processing fee of 50
        total_price += 50
        
        # Create order document
        order = {
            "buyer_id": buyer_id,
            "items": order_items,
            "total_price": total_price,
            "shipping_address": data['shipping_address'],
            "status": "processing",
            "payment_method": data.get('payment_method', 'Razorpay'),
            "payment_status": "paid", # In a real app, verify razorpay_payment_id here
            "created_at": datetime.datetime.utcnow(),
            "updated_at": datetime.datetime.utcnow()
        }
        
        orders_col = db.get_collection(ORDERS_COLLECTION)
        result = orders_col.insert_one(order)
        order['_id'] = str(result.inserted_id)
        order['buyer_id'] = str(order['buyer_id'])
        order['created_at'] = order['created_at'].isoformat()
        order['updated_at'] = order['updated_at'].isoformat()
        
        # Clear cart
        db.get_collection('cart').delete_one({"buyer_id": buyer_id})
        
        return ResponseUtils.success_response(order, 'Order placed successfully', 201)
    
    except Exception as e:
        return ResponseUtils.error_response(str(e), 'Error creating order', 500)

@orders_bp.route('', methods=['GET'])
@token_required
def get_orders():
    try:
        user_id = ObjectId(request.user_id)
        orders_col = db.get_collection(ORDERS_COLLECTION)
        
        if request.user_type == 'buyer':
            orders = list(orders_col.find({"buyer_id": user_id}).sort("created_at", -1))
        else:
            orders = list(orders_col.find({"items.artist_id": str(user_id)}).sort("created_at", -1))
            
        for order in orders:
            order['_id'] = str(order['_id'])
            order['buyer_id'] = str(order['buyer_id'])
            order['created_at'] = order['created_at'].isoformat()
            order['updated_at'] = order['updated_at'].isoformat()
            
        return ResponseUtils.success_response(orders, 'Orders retrieved', 200)
    except Exception as e:
        return ResponseUtils.error_response(str(e), 'Error retrieving orders', 500)
