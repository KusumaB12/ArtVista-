from flask import Blueprint, request
from bson import ObjectId
from db import db, ARTWORKS_COLLECTION, CATEGORIES_COLLECTION
from app.models.models import Category
from app.utils.helpers import ResponseUtils

categories_bp = Blueprint('categories', __name__, url_prefix='/api/categories')

@categories_bp.route('', methods=['GET'])
def get_all_categories():
    """Get all categories"""
    try:
        categories_col = db.get_collection(CATEGORIES_COLLECTION)
        categories = list(categories_col.find({}))
        
        # Format response
        formatted_categories = []
        for category in categories:
            formatted_categories.append({
                'category_id': str(category['_id']),
                'name': category['name'],
                'description': category.get('description'),
                'icon_url': category.get('icon_url'),
                'artwork_count': category.get('artwork_count', 0)
            })
        
        return ResponseUtils.success_response(
            formatted_categories,
            'Categories retrieved successfully', 200
        )
    
    except Exception as e:
        return ResponseUtils.error_response(
            str(e),
            'Error retrieving categories', 500
        )

@categories_bp.route('/<category_id>/artworks', methods=['GET'])
def get_category_artworks(category_id):
    """Get artworks in a category"""
    try:
        categories_col = db.get_collection(CATEGORIES_COLLECTION)
        category = categories_col.find_one({"_id": ObjectId(category_id)})
        
        if not category:
            return ResponseUtils.error_response(
                'Category not found',
                'Category not found', 404
            )
        
        artworks_col = db.get_collection(ARTWORKS_COLLECTION)
        page = request.args.get('page', 1, type=int)
        limit = request.args.get('limit', 12, type=int)
        
        filter_query = {'category': category['name'], 'is_available': True}
        
        # Get total count
        total_count = artworks_col.count_documents(filter_query)
        
        # Pagination
        skip = (page - 1) * limit
        artworks = list(artworks_col.find(filter_query).sort('created_at', -1).skip(skip).limit(limit))
        
        # Format response
        formatted_artworks = []
        for artwork in artworks:
            artwork['_id'] = str(artwork['_id'])
            artwork['artist_id'] = str(artwork['artist_id'])
            artwork['created_at'] = artwork['created_at'].isoformat()
            artwork['updated_at'] = artwork['updated_at'].isoformat()
            formatted_artworks.append(artwork)
        
        response_data = {
            'category': category['name'],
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
            'Category artworks retrieved successfully', 200
        )
    
    except Exception as e:
        return ResponseUtils.error_response(
            str(e),
            'Error retrieving category artworks', 500
        )
