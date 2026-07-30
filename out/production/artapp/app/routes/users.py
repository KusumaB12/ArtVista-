from flask import Blueprint, request
from bson import ObjectId
from db import db, USERS_COLLECTION, ARTWORKS_COLLECTION, ORDERS_COLLECTION
from app.utils.auth import token_required
from app.utils.helpers import ResponseUtils, FileUtils
from datetime import datetime

users_bp = Blueprint('users', __name__, url_prefix='/api/users')

@users_bp.route('/<user_id>', methods=['GET'])
def get_user_profile(user_id):
    """Get user profile"""
    try:
        user_id = ObjectId(user_id)
        users_col = db.get_collection(USERS_COLLECTION)
        
        user = users_col.find_one({"_id": user_id})
        
        if not user:
            return ResponseUtils.error_response(
                'User not found',
                'User not found', 404
            )
        
        # Format response (don't include password)
        user_response = {
            'user_id': str(user['_id']),
            'name': user['name'],
            'email': user['email'],
            'user_type': user['user_type'],
            'phone': user.get('phone'),
            'bio': user.get('bio'),
            'profile_image': user.get('profile_image'),
            'created_at': user['created_at'].isoformat()
        }
        
        return ResponseUtils.success_response(
            user_response,
            'User profile retrieved successfully', 200
        )
    
    except Exception as e:
        return ResponseUtils.error_response(
            str(e),
            'Error retrieving user profile', 500
        )

@users_bp.route('/profile', methods=['GET'])
@token_required
def get_current_user_profile():
    """Get current user profile"""
    try:
        user_id = ObjectId(request.user_id)
        users_col = db.get_collection(USERS_COLLECTION)
        artworks_col = db.get_collection(ARTWORKS_COLLECTION)
        orders_col = db.get_collection(ORDERS_COLLECTION)
        
        user = users_col.find_one({"_id": user_id})
        
        if not user:
            return ResponseUtils.error_response(
                'User not found',
                'User not found', 404
            )
        
        # Calculate counts
        artworks_count = artworks_col.count_documents({"artist_id": user_id})
        
        if user['user_type'] == 'buyer':
            orders_count = orders_col.count_documents({"buyer_id": user_id})
        else:
            orders_count = orders_col.count_documents({"items.artist_id": user_id})
        
        # Format response (don't include password)
        user_response = {
            '_id': str(user['_id']),
            'name': user['name'],
            'email': user['email'],
            'user_type': user['user_type'],
            'phone': user.get('phone'),
            'bio': user.get('bio'),
            'profile_image': user.get('profile_image'),
            'artworks_count': artworks_count,
            'orders_count': orders_count,
            'created_at': user['created_at'].isoformat()
        }
        
        return ResponseUtils.success_response(
            user_response,
            'User profile retrieved successfully', 200
        )
    
    except Exception as e:
        return ResponseUtils.error_response(
            str(e),
            'Error retrieving user profile', 500
        )

@users_bp.route('/profile', methods=['PUT'])
@users_bp.route('/profile', methods=['PATCH'])
@token_required
def update_user_profile():
    """Update user profile (Supports both PUT and PATCH)"""
    try:
        user_id = ObjectId(request.user_id)
        users_col = db.get_collection(USERS_COLLECTION)
        
        user = users_col.find_one({"_id": user_id})
        
        if not user:
            return ResponseUtils.error_response(
                'User not found',
                'User not found', 404
            )
        
        # Detect if it's JSON or Form data
        if request.is_json:
            data = request.get_json()
        else:
            data = request.form
        
        # Update allowed fields
        update_data = {}
        updateable_fields = ['name', 'phone', 'bio']
        
        for field in updateable_fields:
            if field in data:
                update_data[field] = data[field]
        
        if update_data:
            update_data['updated_at'] = datetime.utcnow()
            users_col.update_one({"_id": user_id}, {"$set": update_data})
        
        updated_user = users_col.find_one({"_id": user_id})
        
        # Format response
        user_response = {
            '_id': str(updated_user['_id']),
            'name': updated_user['name'],
            'email': updated_user['email'],
            'user_type': updated_user['user_type'],
            'phone': updated_user.get('phone'),
            'bio': updated_user.get('bio'),
            'profile_image': updated_user.get('profile_image'),
            'created_at': updated_user['created_at'].isoformat()
        }
        
        return ResponseUtils.success_response(
            user_response,
            'User profile updated successfully', 200
        )
    
    except Exception as e:
        return ResponseUtils.error_response(
            str(e),
            'Error updating user profile', 500
        )

@users_bp.route('/profile/image', methods=['POST'])
@token_required
def update_profile_image():
    """Update profile image"""
    try:
        user_id = ObjectId(request.user_id)
        users_col = db.get_collection(USERS_COLLECTION)
        
        if 'profile_image' not in request.files:
            return ResponseUtils.error_response(
                'No image file provided',
                'Validation error', 400
            )
            
        image = request.files['profile_image']
        if image and FileUtils.allowed_file(image.filename):
            # Save new image
            file_path = FileUtils.save_upload_file(image, folder='profiles')
            if file_path:
                # Get current user to delete old image
                user = users_col.find_one({"_id": user_id})
                if user and user.get('profile_image'):
                    FileUtils.delete_file(user['profile_image'])
                
                # Update database
                users_col.update_one(
                    {"_id": user_id}, 
                    {"$set": {"profile_image": file_path, "updated_at": datetime.utcnow()}}
                )
                
                updated_user = users_col.find_one({"_id": user_id})
                
                user_response = {
                    '_id': str(updated_user['_id']),
                    'name': updated_user['name'],
                    'profile_image': updated_user['profile_image'],
                    'user_type': updated_user['user_type']
                }
                
                return ResponseUtils.success_response(
                    user_response,
                    'Profile image updated successfully', 200
                )
        
        return ResponseUtils.error_response(
            'Invalid image file',
            'Validation error', 400
        )
        
    except Exception as e:
        return ResponseUtils.error_response(
            str(e),
            'Error updating profile image', 500
        )
