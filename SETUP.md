# ArtVista Deployment & Setup Guide

## Quick Start Guide

### Prerequisites
- Python 3.8+ and pip
- MongoDB installed and running
- Android Studio (for mobile development)
- Java Development Kit 11+
- Node.js (optional, for frontend tooling)

## Backend Setup (5 minutes)

### Step 1: Navigate to Backend Directory
```bash
cd backend
```

### Step 2: Create Virtual Environment (Recommended)
```bash
python -m venv venv

# On Windows
venv\Scripts\activate

# On macOS/Linux
source venv/bin/activate
```

### Step 3: Install Dependencies
```bash
pip install -r requirements.txt
```

### Step 4: Configure Environment
Create/update `.env` file:
```
FLASK_ENV=development
DEBUG=True
SECRET_KEY=dev-secret-key-change-in-production
JWT_SECRET=dev-jwt-secret-change-in-production
MONGODB_URL=mongodb://localhost:27017/
DATABASE_NAME=artvista_db
CORS_ORIGINS=http://localhost:*,http://10.0.2.2:*
```

### Step 5: Ensure MongoDB is Running
```bash
# Windows (if installed as service)
net start MongoDB

# macOS with Homebrew
brew services start mongodb-community

# Linux
sudo systemctl start mongod

# Or run in Docker
docker run -d -p 27017:27017 --name mongodb mongo:latest
```

### Step 6: Run Backend Server
```bash
python run.py
```

Output should show:
```
✓ MongoDB Connection Successful
 * Running on http://0.0.0.0:5000
```

Test with:
```bash
curl http://localhost:5000/api/health
```

## Frontend Setup (Android)

### Step 1: Open in Android Studio
1. Launch Android Studio
2. Click "Open Project"
3. Navigate to `frontend/ArtVista`
4. Click "Open"

### Step 2: Wait for Gradle Sync
- Android Studio will automatically download dependencies
- This may take 2-5 minutes

### Step 3: Configure API Base URL
Edit `frontend/ArtVista/app/src/main/java/com/artvista/network/RetrofitClient.java`:

```java
// For Android Emulator:
private static final String BASE_URL = "http://10.0.2.2:5000/";

// For Physical Device (replace with your computer's IP):
// private static final String BASE_URL = "http://192.168.x.x:5000/";

// To find your IP:
// Windows: ipconfig
// Mac/Linux: ifconfig
```

### Step 4: Run Application

#### Option A: Android Emulator
1. Click "AVD Manager" in Android Studio
2. Create or select an emulator
3. Click "Run" → Select emulator → Click "OK"

#### Option B: Physical Device
1. Enable Developer Mode on Android device
2. Connect via USB
3. Click "Run" → Select device → Click "OK"

## Database Initialization

### Create Default Categories
Run this script after backend is running:

```python
from db import db
from app.models.models import Category

categories_col = db.get_collection('categories')

default_categories = [
    {"name": "Painting", "description": "Traditional and contemporary paintings"},
    {"name": "Sculpture", "description": "3D sculptural artworks"},
    {"name": "Photography", "description": "Professional and artistic photography"},
    {"name": "Digital Art", "description": "Digital and computer-generated art"},
    {"name": "Drawing", "description": "Pencil, charcoal, and ink drawings"},
    {"name": "Illustration", "description": "Commercial and concept illustrations"},
    {"name": "Printmaking", "description": "Linocuts, etchings, screen prints"},
    {"name": "Mixed Media", "description": "Combination of different art mediums"},
]

for cat_data in default_categories:
    category = Category.create_category(
        name=cat_data["name"],
        description=cat_data["description"]
    )
    categories_col.insert_one(category)

print("Categories created successfully!")
```

## Testing the Application

### Test User Accounts

#### Artist Account
```
Email: artist@test.com
Password: ArtistPass123
User Type: Artist
```

#### Buyer Account
```
Email: buyer@test.com
Password: BuyerPass123
User Type: Buyer
```

### API Testing with cURL

#### Register Artist
```bash
curl -X POST http://localhost:5000/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Test Artist",
    "email": "artist@test.com",
    "password": "ArtistPass123",
    "user_type": "artist",
    "bio": "Professional Artist"
  }'
```

#### Login and Get Token
```bash
curl -X POST http://localhost:5000/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "artist@test.com",
    "password": "ArtistPass123"
  }'
```

#### Get All Artworks
```bash
curl http://localhost:5000/api/artworks?page=1&limit=12
```

## Production Deployment

### Backend Production Setup

#### 1. Install Production Dependencies
```bash
pip install gunicorn
pip install psycopg2-binary  # If using PostgreSQL
```

#### 2. Update Configuration
Create `.env.production`:
```
FLASK_ENV=production
DEBUG=False
SECRET_KEY=your-very-strong-secret-key-here
JWT_SECRET=your-very-strong-jwt-secret-here
MONGODB_URL=mongodb+srv://username:password@cluster.mongodb.net/artvista_db
DATABASE_NAME=artvista_db
CORS_ORIGINS=https://yourdomain.com,https://api.yourdomain.com
```

#### 3. Run with Gunicorn
```bash
gunicorn -w 4 -b 0.0.0.0:5000 app:create_app()
```

#### 4. Use Nginx as Reverse Proxy
```nginx
server {
    listen 80;
    server_name api.artvista.com;

    location / {
        proxy_pass http://127.0.0.1:5000;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
    }
}
```

#### 5. Setup SSL/HTTPS
```bash
# Using Let's Encrypt
sudo apt-get install certbot python3-certbot-nginx
sudo certbot --nginx -d api.artvista.com
```

### Frontend Production Build

#### Generate Signed APK
1. Build Menu → Generate Signed Bundle/APK
2. Create or select keystore
3. Enter keystore password
4. Select "APK" option
5. Choose release build type
6. Click Finish

#### Generate App Bundle (for Play Store)
1. Build Menu → Generate Signed Bundle/APK
2. Select "Android App Bundle"
3. Follow same steps as above

### Docker Deployment

#### Dockerfile for Backend
```dockerfile
FROM python:3.11-slim

WORKDIR /app

COPY requirements.txt .
RUN pip install --no-cache-dir -r requirements.txt

COPY . .

ENV FLASK_ENV=production
ENV FLASK_APP=run.py

EXPOSE 5000

CMD ["gunicorn", "-w", "4", "-b", "0.0.0.0:5000", "app:create_app()"]
```

#### Docker Compose
```yaml
version: '3.8'

services:
  mongodb:
    image: mongo:latest
    ports:
      - "27017:27017"
    volumes:
      - mongodb_data:/data/db

  backend:
    build: ./backend
    ports:
      - "5000:5000"
    environment:
      - MONGODB_URL=mongodb://mongodb:27017/
      - DATABASE_NAME=artvista_db
      - FLASK_ENV=production
    depends_on:
      - mongodb

  nginx:
    image: nginx:latest
    ports:
      - "80:80"
      - "443:443"
    volumes:
      - ./nginx.conf:/etc/nginx/nginx.conf
    depends_on:
      - backend

volumes:
  mongodb_data:
```

Run with:
```bash
docker-compose up -d
```

## Monitoring & Logs

### Backend Logs
```bash
# Development
tail -f debug.log

# Production with systemd
journalctl -u artvista-api -f
```

### Performance Monitoring
```bash
# Monitor MongoDB
mongosh
> db.stats()

# Monitor Flask
pip install flask-monitoring-dashboard
```

## Troubleshooting

### Backend Issues

**Port 5000 already in use**
```bash
# Windows
netstat -ano | findstr :5000
taskkill /PID <PID> /F

# Mac/Linux
lsof -i :5000
kill -9 <PID>
```

**MongoDB connection refused**
```bash
# Check if MongoDB is running
ps aux | grep mongod

# Start MongoDB if not running
mongod
```

**CORS errors**
- Update CORS_ORIGINS in .env
- Include protocol (http/https) and port

### Frontend Issues

**Build gradle errors**
```bash
# Clean and rebuild
./gradlew clean
./gradlew build
```

**Emulator network issues**
- Ensure backend API is accessible: `curl http://10.0.2.2:5000/api/health`
- Check firewall settings
- Restart emulator

## Performance Optimization

### Backend
1. Add database indexes
2. Implement caching (Redis)
3. Use connection pooling
4. Compress API responses

### Frontend
1. Lazy load images
2. Implement pagination
3. Cache user preferences
4. Compress assets

## Security Checklist

- [ ] Change all default secrets
- [ ] Enable HTTPS
- [ ] Set up firewall rules
- [ ] Enable database authentication
- [ ] Implement rate limiting
- [ ] Set up API key authentication
- [ ] Enable CORS for specific domains only
- [ ] Implement input validation
- [ ] Set up logging and monitoring
- [ ] Regular security updates

## Backup & Recovery

### MongoDB Backup
```bash
mongodump --out ./backup

# Restore
mongorestore ./backup
```

### Automated Backup
```bash
# Create backup script
#!/bin/bash
DATE=$(date +%Y%m%d_%H%M%S)
mongodump --out ./backups/backup_$DATE
```

## Next Steps

1. **Implement Frontend Screens**
   - Create fragment-based UI architecture
   - Add navigation drawer
   - Implement search and filter

2. **Add More Features**
   - Shopping cart persistence
   - Wishlist functionality
   - Reviews and ratings
   - Social features

3. **Setup CI/CD**
   - GitHub Actions for automated testing
   - Automated deployment

4. **Scale Infrastructure**
   - Load balancing
   - Database replication
   - CDN for images

---

For more detailed information, see [README.md](../README.md)
