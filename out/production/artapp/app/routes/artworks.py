from flask import Blueprint, request
from bson import ObjectId
from db import db, ARTWORKS_COLLECTION, USERS_COLLECTION
from app.models.models import Artwork
from app.utils.auth import AuthUtils, token_required, artist_required
from app.utils.helpers import ResponseUtils, ValidationUtils, FileUtils
from datetime import datetime

artworks_bp = Blueprint('artworks', __name__, url_prefix='/api/artworks')

def format_artwork(artwork):
    """Helper function to convert ObjectId to string and format dates"""
    if not artwork:
        return None
    
    artwork['_id'] = str(artwork['_id'])
    artwork['artist_id'] = str(artwork['artist_id'])
    
    if 'created_at' in artwork and isinstance(artwork['created_at'], datetime):
        artwork['created_at'] = artwork['created_at'].isoformat()
    if 'updated_at' in artwork and isinstance(artwork['updated_at'], datetime):
        artwork['updated_at'] = artwork['updated_at'].isoformat()
        
    if 'liked_by' in artwork:
        artwork['liked_by'] = [str(uid) for uid in artwork['liked_by']]
        
    return artwork

@artworks_bp.route('', methods=['POST'])
@token_required
@artist_required
def upload_artwork():
    """Upload a new artwork (artist only)"""
    try:
        artist_id = ObjectId(request.user_id)
        
        # Validate form data
        required_fields = ['title', 'description', 'category', 'price']
        missing_fields = [field for field in required_fields if field not in request.form]
        
        if missing_fields:
            return ResponseUtils.error_response(
                f'Missing fields: {", ".join(missing_fields)}',
                'Validation error', 400
            )
        
        # Validate artwork data
        is_valid, errors = ValidationUtils.validate_artwork_data(request.form)
        if not is_valid:
            return ResponseUtils.error_response(
                errors,
                'Validation error', 400
            )
        
        # Handle image upload
        image_urls = []
        if 'images' in request.files:
            images = request.files.getlist('images')
            for image in images:
                if image and FileUtils.allowed_file(image.filename):
                    file_path = FileUtils.save_upload_file(image, folder='artworks')
                    if file_path:
                        image_urls.append(file_path)
        
        # Create artwork
        artwork = Artwork.create_artwork(
            artist_id=artist_id,
            title=request.form['title'],
            description=request.form['description'],
            category=request.form['category'],
            price=request.form['price'],
            image_url=image_urls[0] if image_urls else None
        )
        
        artwork['image_urls'] = image_urls
        artwork['dimensions'] = request.form.get('dimensions')
        artwork['medium'] = request.form.get('medium')
        
        # Save to database
        artworks_col = db.get_collection(ARTWORKS_COLLECTION)
        result = artworks_col.insert_one(artwork)
        
        # Format response
        artwork = format_artwork(artwork)
        
        return ResponseUtils.success_response(
            artwork,
            'Artwork uploaded successfully', 201
        )
    
    except Exception as e:
        return ResponseUtils.error_response(
            str(e),
            'Error uploading artwork', 500
        )

@artworks_bp.route('', methods=['GET'])
def get_all_artworks():
    """Get all artworks with optional filtering"""
    try:
        artworks_col = db.get_collection(ARTWORKS_COLLECTION)
        
        # Get query parameters
        category = request.args.get('category')
        min_price = request.args.get('min_price', type=float)
        max_price = request.args.get('max_price', type=float)
        search = request.args.get('search')
        page = request.args.get('page', 1, type=int)
        limit = request.args.get('limit', 12, type=int)
        
        # Build filter
        filter_query = {'is_available': True}
        
        if category:
            filter_query['category'] = category
        
        if min_price:
            filter_query['price'] = {'$gte': min_price}
        
        if max_price:
            if 'price' in filter_query:
                filter_query['price']['$lte'] = max_price
            else:
                filter_query['price'] = {'$lte': max_price}
        
        if search:
            filter_query['$or'] = [
                {'title': {'$regex': search, '$options': 'i'}},
                {'description': {'$regex': search, '$options': 'i'}}
            ]
        
        # Get total count
        total_count = artworks_col.count_documents(filter_query)
        
        # Pagination
        skip = (page - 1) * limit
        artworks = list(artworks_col.find(filter_query).sort('created_at', -1).skip(skip).limit(limit))
        
        # Format response
        formatted_artworks = [format_artwork(artwork) for artwork in artworks]
        
        response_data = {
            'artworks': formatted_artworks,
            'pagination': {
                'page': page,
                'limit': limit,
                'total_count': total_count,
                'total_pages': (total_count + limit - 1) // limit
            }
        }
        
        return ResponseUtils.success_response(
            response_data,
            'Artworks retrieved successfully', 200
        )
    
    except Exception as e:
        return ResponseUtils.error_response(
            str(e),
            'Error retrieving artworks', 500
        )

@artworks_bp.route('/<artwork_id>', methods=['GET'])
def get_artwork_detail(artwork_id):
    """Get artwork details"""
    try:
        artwork_id = ObjectId(artwork_id)
        artworks_col = db.get_collection(ARTWORKS_COLLECTION)
        
        artwork = artworks_col.find_one({"_id": artwork_id})
        
        if not artwork:
            return ResponseUtils.error_response(
                'Artwork not found',
                'Artwork not found', 404
            )
        
        # Increment view count
        artworks_col.update_one(
            {"_id": artwork_id},
            {"$inc": {"view_count": 1}}
        )
        
        # Get artist info
        users_col = db.get_collection(USERS_COLLECTION)
        artist = users_col.find_one({"_id": artwork['artist_id']})
        
        # Format response
        artwork = format_artwork(artwork)
        
        if artist:
            artwork['artist_info'] = {
                'artist_id': str(artist['_id']),
                'name': artist['name'],
                'bio': artist.get('bio'),
                'profile_image': artist.get('profile_image')
            }
        
        return ResponseUtils.success_response(
            artwork,
            'Artwork details retrieved successfully', 200
        )
    
    except Exception as e:
        return ResponseUtils.error_response(
            str(e),
            'Error retrieving artwork', 500
        )

@artworks_bp.route('/<artwork_id>', methods=['PUT'])
@token_required
@artist_required
def update_artwork(artwork_id):
    """Update artwork (artist only)"""
    try:
        artwork_id = ObjectId(artwork_id)
        artist_id = ObjectId(request.user_id)
        
        artworks_col = db.get_collection(ARTWORKS_COLLECTION)
        artwork = artworks_col.find_one({"_id": artwork_id})
        
        if not artwork:
            return ResponseUtils.error_response(
                'Artwork not found',
                'Artwork not found', 404
            )
        
        # Check authorization
        if artwork['artist_id'] != artist_id:
            return ResponseUtils.error_response(
                'Unauthorized access',
                'Access denied', 403
            )
        
        data = request.form
        
        # Update fields
        update_data = {}
        updateable_fields = ['title', 'description', 'category', 'price', 'dimensions', 'medium', 'is_available']
        
        for field in updateable_fields:
            if field in data:
                if field == 'price':
                    update_data[field] = float(data[field])
                elif field == 'is_available':
                    update_data[field] = data[field].lower() == 'true'
                else:
                    update_data[field] = data[field]
        
        # Handle new images
        if 'images' in request.files:
            images = request.files.getlist('images')
            new_image_urls = []
            for image in images:
                if image and FileUtils.allowed_file(image.filename):
                    file_path = FileUtils.save_upload_file(image, folder='artworks')
                    if file_path:
                        new_image_urls.append(file_path)
            
            if new_image_urls:
                update_data['image_urls'] = new_image_urls
        
        if update_data:
            update_data['updated_at'] = datetime.utcnow()
            artworks_col.update_one({"_id": artwork_id}, {"$set": update_data})
        
        updated_artwork = artworks_col.find_one({"_id": artwork_id})
        updated_artwork = format_artwork(updated_artwork)
        
        return ResponseUtils.success_response(
            updated_artwork,
            'Artwork updated successfully', 200
        )
    
    except Exception as e:
        return ResponseUtils.error_response(
            str(e),
            'Error updating artwork', 500
        )

@artworks_bp.route('/<artwork_id>', methods=['DELETE'])
@token_required
@artist_required
def delete_artwork(artwork_id):
    """Delete artwork (artist only)"""
    try:
        artwork_id = ObjectId(artwork_id)
        artist_id = ObjectId(request.user_id)
        
        artworks_col = db.get_collection(ARTWORKS_COLLECTION)
        artwork = artworks_col.find_one({"_id": artwork_id})
        
        if not artwork:
            return ResponseUtils.error_response(
                'Artwork not found',
                'Artwork not found', 404
            )
        
        # Check authorization
        if artwork['artist_id'] != artist_id:
            return ResponseUtils.error_response(
                'Unauthorized access',
                'Access denied', 403
            )
        
        # Delete images
        for image_url in artwork.get('image_urls', []):
            FileUtils.delete_file(image_url)
        
        # Delete from database
        artworks_col.delete_one({"_id": artwork_id})
        
        return ResponseUtils.success_response(
            None,
            'Artwork deleted successfully', 200
        )
    
    except Exception as e:
        return ResponseUtils.error_response(
            str(e),
            'Error deleting artwork', 500
        )

@artworks_bp.route('/<artwork_id>/like', methods=['POST'])
@token_required
def like_artwork(artwork_id):
    """Like/Unlike an artwork"""
    try:
        artwork_id = ObjectId(artwork_id)
        user_id = ObjectId(request.user_id)
        
        artworks_col = db.get_collection(ARTWORKS_COLLECTION)
        artwork = artworks_col.find_one({"_id": artwork_id})
        
        if not artwork:
            return ResponseUtils.error_response(
                'Artwork not found',
                'Artwork not found', 404
            )
        
        liked_by = artwork.get('liked_by', [])
        
        if user_id in liked_by:
            # Unlike
            artworks_col.update_one(
                {"_id": artwork_id},
                {
                    "$pull": {"liked_by": user_id},
                    "$inc": {"likes": -1}
                }
            )
            action = "unliked"
        else:
            # Like
            artworks_col.update_one(
                {"_id": artwork_id},
                {
                    "$push": {"liked_by": user_id},
                    "$inc": {"likes": 1}
                }
            )
            action = "liked"
        
        updated_artwork = artworks_col.find_one({"_id": artwork_id})
        updated_artwork = format_artwork(updated_artwork)
        
        return ResponseUtils.success_response(
            updated_artwork,
            f'Artwork {action} successfully', 200
        )
    
    except Exception as e:
        return ResponseUtils.error_response(
            str(e),
            'Error liking artwork', 500
        )

@artworks_bp.route('/artist/<artist_id>', methods=['GET'])
def get_artist_artworks(artist_id):
    """Get all artworks by a specific artist"""
    try:
        artist_id = ObjectId(artist_id)
        artworks_col = db.get_collection(ARTWORKS_COLLECTION)
        
        page = request.args.get('page', 1, type=int)
        limit = request.args.get('limit', 12, type=int)
        
        filter_query = {'artist_id': artist_id, 'is_available': True}
        
        # Get total count
        total_count = artworks_col.count_documents(filter_query)
        
        # Pagination
        skip = (page - 1) * limit
        artworks = list(artworks_col.find(filter_query).sort('created_at', -1).skip(skip).limit(limit))
        
        # Format response
        formatted_artworks = [format_artwork(artwork) for artwork in artworks]
        
        response_data = {
            'artworks': formatted_artworks,
            'pagination': {
                'page': page,
                'limit': limit,
                'total_count': total_count,
                'total_pages': (total_count + limit - 1) // limit
            }
        }
        
        return ResponseUtils.success_response(
            response_data,
            'Artist artworks retrieved successfully', 200
        )
    
    except Exception as e:
        return ResponseUtils.error_response(
            str(e),
            'Error retrieving artist artworks', 500
        )
