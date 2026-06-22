import jwt
import hashlib
import os
from datetime import datetime, timedelta, timezone
from functools import wraps
from flask import request, jsonify
from app.config import get_config

config = get_config()


class AuthUtils:
    """Authentication and Security Utilities"""
    
    @staticmethod
    def hash_password(password):
        """Hash a password using SHA-256"""
        salt = os.urandom(32)
        pwd_hash = hashlib.pbkdf2_hmac('sha256', password.encode(), salt, 100000)
        return salt.hex() + ':' + pwd_hash.hex()
    
    @staticmethod
    def verify_password(stored_hash, provided_password):
        """Verify a password against its hash"""
        try:
            salt, pwd_hash = stored_hash.split(':')
            pwd_hash_provided = hashlib.pbkdf2_hmac('sha256', 
                                                   provided_password.encode(), 
                                                   bytes.fromhex(salt), 
                                                   100000).hex()
            return pwd_hash == pwd_hash_provided
        except Exception:
            return False
    
    @staticmethod
    def generate_token(user_id, user_type, email):
        """Generate JWT token"""
        now = datetime.now(timezone.utc)
        payload = {
            'user_id': str(user_id),
            'user_type': user_type,
            'email': email,
            'iat': now,
            'exp': now + timedelta(hours=config.JWT_EXPIRATION_HOURS)
        }
        token = jwt.encode(payload, config.JWT_SECRET, algorithm=config.JWT_ALGORITHM)
        return token
    
    @staticmethod
    def verify_token(token):
        """Verify JWT token"""
        try:
            payload = jwt.decode(token, config.JWT_SECRET, algorithms=[config.JWT_ALGORITHM])
            return payload
        except (jwt.ExpiredSignatureError, jwt.InvalidTokenError):
            return None

def token_required(f):
    """Decorator to require valid JWT token"""
    @wraps(f)
    def decorated(*args, **kwargs):
        token = None
        
        if 'Authorization' in request.headers:
            auth_header = request.headers['Authorization']
            try:
                token = auth_header.split(" ")[1]
            except IndexError:
                return jsonify({'error': 'Invalid token format'}), 401
        
        if not token:
            return jsonify({'error': 'Token is missing'}), 401
        
        payload = AuthUtils.verify_token(token)
        if not payload:
            return jsonify({'error': 'Token is invalid or expired'}), 401
        
        request.user_id = payload['user_id']
        request.user_type = payload['user_type']
        request.email = payload['email']
        
        return f(*args, **kwargs)
    
    return decorated

def artist_required(f):
    """Decorator to require artist user type"""
    @wraps(f)
    def decorated(*args, **kwargs):
        if not hasattr(request, 'user_type') or request.user_type != 'artist':
            return jsonify({'error': 'Artist access required'}), 403
        return f(*args, **kwargs)
    return decorated

def buyer_required(f):
    """Decorator to require buyer user type"""
    @wraps(f)
    def decorated(*args, **kwargs):
        if not hasattr(request, 'user_type') or request.user_type != 'buyer':
            return jsonify({'error': 'Buyer access required'}), 403
        return f(*args, **kwargs)
    return decorated
