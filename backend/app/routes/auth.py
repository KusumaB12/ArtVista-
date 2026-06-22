from flask import Blueprint, request
from bson import ObjectId
from db import db, USERS_COLLECTION
from app.models.models import User
from app.utils.auth import AuthUtils
from app.utils.helpers import ResponseUtils, ValidationUtils

auth_bp = Blueprint('auth', __name__, url_prefix='/api/auth')

@auth_bp.route('/register', methods=['POST'])
def register():
    """User registration (Artist or Buyer)"""
    try:
        data = request.get_json()
        
        # Validate required fields
        required_fields = ['name', 'email', 'password', 'user_type']
        missing_fields = [field for field in required_fields if field not in data]
        
        if missing_fields:
            return ResponseUtils.error_response(
                f'Missing fields: {", ".join(missing_fields)}',
                'Validation error', 400
            )
        
        # Validate user type
        if data['user_type'] not in ['artist', 'buyer']:
            return ResponseUtils.error_response(
                'user_type must be either "artist" or "buyer"',
                'Validation error', 400
            )
        
        # Validate email
        if not ValidationUtils.validate_email(data['email']):
            return ResponseUtils.error_response(
                'Invalid email format',
                'Validation error', 400
            )
        
        # Validate password
        is_valid, message = ValidationUtils.validate_password(data['password'])
        if not is_valid:
            return ResponseUtils.error_response(
                message,
                'Validation error', 400
            )
        
        # Check if user already exists
        users_col = db.get_collection(USERS_COLLECTION)
        existing_user = users_col.find_one({"email": data['email']})
        
        if existing_user:
            return ResponseUtils.error_response(
                'Email already registered',
                'User already exists', 400
            )
        
        # Create new user
        password_hash = AuthUtils.hash_password(data['password'])
        user = User.create_user(
            name=data['name'],
            email=data['email'],
            password_hash=password_hash,
            user_type=data['user_type'],
            phone=data.get('phone'),
            bio=data.get('bio')
        )
        
        result = users_col.insert_one(user)
        
        # Generate token
        token = AuthUtils.generate_token(result.inserted_id, data['user_type'], data['email'])
        
        user_response = {
            'user_id': str(result.inserted_id),
            'name': user['name'],
            'email': user['email'],
            'user_type': user['user_type'],
            'token': token
        }
        
        return ResponseUtils.success_response(
            user_response,
            'User registered successfully', 201
        )
    
    except Exception as e:
        return ResponseUtils.error_response(
            str(e),
            'Error during registration', 500
        )

@auth_bp.route('/login', methods=['POST'])
def login():
    """User login"""
    try:
        data = request.get_json()
        
        # Validate required fields
        if not data or 'email' not in data or 'password' not in data:
            return ResponseUtils.error_response(
                'Email and password are required',
                'Validation error', 400
            )
        
        # Find user
        users_col = db.get_collection(USERS_COLLECTION)
        user = users_col.find_one({"email": data['email']})
        
        if not user:
            return ResponseUtils.error_response(
                'Invalid email or password',
                'Authentication failed', 401
            )
        
        # Verify password
        if not AuthUtils.verify_password(user['password'], data['password']):
            return ResponseUtils.error_response(
                'Invalid email or password',
                'Authentication failed', 401
            )
        
        # Generate token
        token = AuthUtils.generate_token(user['_id'], user['user_type'], user['email'])
        
        user_response = {
            'user_id': str(user['_id']),
            'name': user['name'],
            'email': user['email'],
            'user_type': user['user_type'],
            'phone': user.get('phone'),
            'bio': user.get('bio'),
            'token': token
        }
        
        return ResponseUtils.success_response(
            user_response,
            'Login successful', 200
        )
    
    except Exception as e:
        return ResponseUtils.error_response(
            str(e),
            'Error during login', 500
        )

@auth_bp.route('/verify-token', methods=['POST'])
def verify_token():
    """Verify JWT token"""
    try:
        if 'Authorization' not in request.headers:
            return ResponseUtils.error_response(
                'Token is missing',
                'Authentication failed', 401
            )
        
        auth_header = request.headers['Authorization']
        try:
            token = auth_header.split(" ")[1]
        except IndexError:
            return ResponseUtils.error_response(
                'Invalid token format',
                'Authentication failed', 401
            )
        
        payload = AuthUtils.verify_token(token)
        
        if not payload:
            return ResponseUtils.error_response(
                'Token is invalid or expired',
                'Authentication failed', 401
            )
        
        return ResponseUtils.success_response(
            payload,
            'Token is valid', 200
        )
    
    except Exception as e:
        return ResponseUtils.error_response(
            str(e),
            'Error verifying token', 500
        )
