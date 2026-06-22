# ArtVista: A Full-Stack Digital Art Marketplace

ArtVista is a professional digital gallery and e-commerce platform that allows artists to showcase their creativity and collectors to discover and buy unique artwork. It provides a seamless experience for both artists (sellers) and buyers (collectors).

---

## 1. Project Overview
This project is built using a **Decoupled Architecture**, consisting of a native Android mobile application and a robust Python-based REST API.

*   **Frontend (The App):** Native Android application built with Java and Material Design.
*   **Backend (The Brain):** RESTful API built using Python and the Flask framework.
*   **Database (The Memory):** MongoDB for scalable and flexible data storage of artworks, users, and transactions.

---

## 2. Key Features

### For Artists
- **Secure Registration & Profile**: Create an artist profile with a bio.
- **Artwork Management**: Upload artworks with multiple images, pricing, and descriptions.
- **Sales Tracking**: View incoming orders and update their fulfillment status (Processing, Shipped, Delivered).
- **Personal Gallery**: Manage your inventory and availability.

### For Buyers
- **Discovery**: Browse artworks by category, price, or search terms.
- **Shopping Cart**: Add multiple items to a persistent cart.
- **Secure Checkout**: Simple checkout process with shipping information.
- **Order History**: Track your purchases and their delivery status.
- **Engagement**: Like artworks to save them for later.

---

## 3. Inventory of Files (What and Why)

### **A. Backend (The Brain) - `backend/`**
| File Name | Purpose |
| :--- | :--- |
| **`run.py`** | The entry point for the Flask server. |
| **`db.py`** | Database singleton for MongoDB connection management. |
| **`app/routes/auth.py`** | Handles JWT-based authentication and user registration. |
| **`app/routes/artworks.py`** | Manages artwork CRUD operations and gallery browsing. |
| **`app/routes/cart.py`** | Handles shopping cart persistence for buyers. |
| **`app/routes/orders.py`** | Manages the order lifecycle from creation to delivery. |
| **`app/routes/users.py`** | Manages user profiles for both artists and buyers. |
| **`.env`** | Secure storage for configuration and secret keys. |
| **`requirements.txt`** | Python dependency list. |
| **`Dockerfile`** | Containerization configuration for production deployment. |

### **B. Frontend (The App) - `frontend/ArtVista`**
| File Name | Purpose |
| :--- | :--- |
| **`RetrofitClient.java`** | Network configuration for API communication. |
| **`ApiService.java`** | REST API interface definitions for Retrofit. |
| **`SharedPreferencesManager.java`** | Local persistence for user sessions and tokens. |
| **`ArtworkAdapter.java`** | Manages the display of artwork cards in lists. |
| **`ui/` (Package)** | Contains all Activities for Auth, Artist features, Cart, and Checkout. |
| **`layout/*.xml`** | UI definitions for all screens. |
| **`AndroidManifest.xml`** | App configuration, including permissions and activity declarations. |

---

## 4. Setup Guide (Quick Start)

Detailed instructions can be found in **[SETUP.md](./SETUP.md)**.

1.  **Start Database:** Ensure MongoDB is running on your system.
2.  **Start Backend:**
    ```bash
    cd backend
    pip install -r requirements.txt
    python run.py
    ```
3.  **Connect App:** Update the `BASE_URL` in `RetrofitClient.java` to point to your server IP.
4.  **Run App:** Build and run the project in Android Studio.

---

## 5. Technical Highlights
*   **JWT Security:** Secure token-based authentication with role-based access control.
*   **Responsive UI:** Material Design components and Glide image loading for a premium feel.
*   **Scalable Backend:** Optimized MongoDB queries and connection pooling.
*   **Clean Architecture:** Well-organized codebase following best practices for both Python and Java.

---
**🎨 ArtVista - Transform Art Into Opportunity!**
