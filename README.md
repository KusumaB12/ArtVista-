# ArtVista: A Full-Stack Digital Art Marketplace

ArtVista is a professional digital gallery and e-commerce platform that allows artists to showcase their creativity and collectors to discover and buy unique artwork.

---

## 📸 App Screenshots
| Login Screen | Home Gallery | Payment Checkout |
| :---: | :---: | :---: |
| <img src="screenshots/login.png" width="200"> | <img src="screenshots/home.png" width="200"> | <img src="screenshots/payment.png" width="200"> |

> *Note: Replace login.png, home.png, etc. with your actual filenames in the screenshots folder.*

---

## 1. Project Overview
This project is built using a **Decoupled Architecture**, consisting of a native Android mobile application and a robust Python-based REST API.

*   **Frontend (The App):** Native Android application built with Java and Material Design.
*   **Backend (The Brain):** RESTful API built using Python and the Flask framework.
*   **Database (The Memory):** MongoDB for scalable and flexible data storage.

---

## 2. Key Features

### For Artists
- **Secure Registration & Profile**: Create an artist profile with a bio.
- **Artwork Management**: Upload artworks with multiple images and pricing.
- **Sales Tracking**: View incoming orders and update status.

### For Buyers
- **Discovery**: Browse artworks by category, price, or search.
- **Shopping Cart**: Add items to a persistent cart.
- **Secure Razorpay Checkout**: Integrated payment gateway for safe transactions.

---

## 3. Inventory of Files (What and Why)

### **A. Backend (The Brain) - `backend/`**
| File Name | Purpose |
| :--- | :--- |
| **`run.py`** | The entry point for the Flask server. |
| **`app/routes/orders.py`** | Manages the order lifecycle and Razorpay integration. |
| **`.env`** | Secure storage for API keys and secrets. |

### **B. Frontend (The App) - `frontend/ArtVista`**
| File Name | Purpose |
| :--- | :--- |
| **`CheckoutActivity.java`** | Handles the final checkout and Razorpay payment. |
| **`ApiService.java`** | REST API interface definitions. |

---

## 4. Setup Guide
Detailed instructions can be found in **[SETUP.md](./SETUP.md)**.

---
**🎨 ArtVista - Transform Art Into Opportunity!**
