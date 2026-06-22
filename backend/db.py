from pymongo import MongoClient
import os
from dotenv import load_dotenv

load_dotenv()

# MongoDB Connection Configuration
MONGODB_URL = os.getenv('MONGODB_URL', 'mongodb://localhost:27017/')
DATABASE_NAME = os.getenv('DATABASE_NAME', 'artvista_db')

class Database:
    """MongoDB Database Connection Handler"""
    
    _instance = None
    _client = None
    _db = None
    
    def __new__(cls):
        if cls._instance is None:
            cls._instance = super(Database, cls).__new__(cls)
        return cls._instance
    
    def __init__(self):
        if self._client is None:
            try:
                self._client = MongoClient(MONGODB_URL)
                self._db = self._client[DATABASE_NAME]
                # Test connection
                self._client.admin.command('ping')
                print("✓ MongoDB Connection Successful")
            except Exception as e:
                print(f"✗ MongoDB Connection Failed: {str(e)}")
                raise e
    
    def get_db(self):
        """Get database instance"""
        return self._db
    
    def get_collection(self, collection_name):
        """Get a specific collection"""
        return self._db[collection_name]
    
    def close(self):
        """Close database connection"""
        if self._client:
            self._client.close()
            print("✓ MongoDB Connection Closed")

# Initialize database
db = Database()

# Collection names
USERS_COLLECTION = 'users'
ARTWORKS_COLLECTION = 'artworks'
ORDERS_COLLECTION = 'orders'
CART_COLLECTION = 'cart'
CATEGORIES_COLLECTION = 'categories'
