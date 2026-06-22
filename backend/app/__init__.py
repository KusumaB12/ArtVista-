from flask import Flask, jsonify, send_from_directory
from flask_cors import CORS
import os
from app.config import get_config
from app.routes.auth import auth_bp
from app.routes.artworks import artworks_bp
from app.routes.orders import orders_bp
from app.routes.users import users_bp
from app.routes.categories import categories_bp
from app.routes.cart import cart_bp

def create_app():
    """Create and configure Flask application"""
    
    app = Flask(__name__)
    config = get_config()
    
    # Load configuration
    app.config.from_object(config)
    
    # Setup upload folder (Absolute Path)
    # Using parent directory of 'app' to reach the project root 'uploads' folder
    base_dir = os.path.abspath(os.path.join(os.path.dirname(__file__), '..'))
    upload_folder = os.path.join(base_dir, 'uploads')

    if not os.path.exists(upload_folder):
        os.makedirs(upload_folder)

    # Static file serving for uploads (Handles subfolders like artworks/)
    @app.route('/uploads/<path:filename>')
    def uploaded_file(filename):
        return send_from_directory(upload_folder, filename)
    
    # Enable CORS
    CORS(app, resources={r"/*": {"origins": "*"}})
    
    # Register blueprints
    app.register_blueprint(auth_bp)
    app.register_blueprint(artworks_bp)
    app.register_blueprint(orders_bp)
    app.register_blueprint(users_bp)
    app.register_blueprint(categories_bp)
    app.register_blueprint(cart_bp)
    
    # Health check
    @app.route('/api/health', methods=['GET'])
    def health_check():
        return jsonify({'status': 'success', 'message': 'ArtVista API is running'}), 200
    
    return app
