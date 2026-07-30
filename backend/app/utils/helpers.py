import os
import cloudinary
import cloudinary.uploader
from flask import jsonify
from werkzeug.utils import secure_filename
from app.config import get_config

config = get_config()

# Initialize Cloudinary if keys are present
if os.getenv('CLOUDINARY_CLOUD_NAME'):
    cloudinary.config(
        cloud_name=os.getenv('CLOUDINARY_CLOUD_NAME'),
        api_key=os.getenv('CLOUDINARY_API_KEY'),
        api_secret=os.getenv('CLOUDINARY_API_SECRET'),
        secure=True
    )

class FileUtils:
    """File Upload and Management Utilities"""
    
    @staticmethod
    def allowed_file(filename):
        """Check if file extension is allowed"""
        return '.' in filename and filename.rsplit('.', 1)[1].lower() in config.ALLOWED_EXTENSIONS
    
    @staticmethod
    def save_upload_file(file, folder='artworks'):
        """Save an uploaded file to Cloudinary (Production) or Locally (Dev)"""
        if not file or file.filename == '':
            return None
        
        if not FileUtils.allowed_file(file.filename):
            return None

        # If Cloudinary is configured, use it (Best for Deployment)
        if os.getenv('CLOUDINARY_CLOUD_NAME'):
            try:
                upload_result = cloudinary.uploader.upload(file, folder=f"artvista/{folder}")
                return upload_result['secure_url']
            except Exception as e:
                print(f"Cloudinary Upload Error: {str(e)}")
                # Fallback to local if cloudinary fails

        # Local Save (for development)
        filename = secure_filename(file.filename)
        timestamp = str(int(__import__('time').time()))
        filename = f"{timestamp}_{filename}"
        
        upload_path = os.path.join(config.UPLOAD_FOLDER, folder)
        os.makedirs(upload_path, exist_ok=True)
        
        file.save(os.path.join(upload_path, filename))
        return os.path.join('uploads', folder, filename)
    
    @staticmethod
    def delete_file(file_path):
        """Delete a file"""
        if file_path.startswith('http'):
            # It's a cloud URL, usually we don't delete from code in basic setups
            return True
        try:
            if os.path.exists(file_path):
                os.remove(file_path)
                return True
        except Exception as e:
            print(f"Error deleting file: {str(e)}")
        return False

class ValidationUtils:
    """Data Validation Utilities"""
    
    @staticmethod
    def validate_email(email):
        """Validate email format"""
        import re
        pattern = r'^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$'
        return re.match(pattern, email) is not None
    
    @staticmethod
    def validate_password(password):
        """Validate password strength"""
        if len(password) < 8:
            return False, "Password must be at least 8 characters long"
        if not any(char.isupper() for char in password):
            return False, "Password must contain at least one uppercase letter"
        if not any(char.isdigit() for char in password):
            return False, "Password must contain at least one digit"
        return True, "Password is valid"
    
    @staticmethod
    def validate_artwork_data(data):
        """Validate artwork data"""
        required_fields = ['title', 'description', 'category', 'price']
        errors = []
        
        for field in required_fields:
            if field not in data or not data[field]:
                errors.append(f"{field} is required")
        
        if 'price' in data:
            try:
                price = float(data['price'])
                if price <= 0:
                    errors.append("Price must be greater than 0")
            except (ValueError, TypeError):
                errors.append("Price must be a valid number")
        
        if len(data.get('title', '')) < 3:
            errors.append("Title must be at least 3 characters long")
        
        if len(data.get('description', '')) < 10:
            errors.append("Description must be at least 10 characters long")
        
        return len(errors) == 0, errors

class ResponseUtils:
    """Response formatting utilities"""
    
    @staticmethod
    def success_response(data=None, message="Success", status_code=200):
        """Format a successful response"""
        response = {
            'success': True,
            'message': message,
            'data': data
        }
        return jsonify(response), status_code
    
    @staticmethod
    def error_response(error, message="Error occurred", status_code=400):
        """Format an error response"""
        response = {
            'success': False,
            'message': message,
            'error': error if isinstance(error, list) else [error]
        }
        return jsonify(response), status_code
