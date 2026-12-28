# COMPLETE POSTMAN TESTING GUIDE (A to Z)

This guide provides the exact requests, headers, bodies, and multipart parameters for testing the entire Spring Boot Ecommerce Microservices platform from start to finish.

**API Gateway Base URL**: `http://localhost:8080`

---

## 📋 Table of Contents
1. [Admin Authentication (Pre-seeded)](#1-admin-authentication)
2. [Customer Registration & Login](#2-customer-registration--login)
3. [Seller Registration (Awaiting Approval)](#3-seller-registration-awaiting-approval)
4. [Admin Approves Seller (Email Notification)](#4-admin-approves-seller)
5. [Seller Login](#5-seller-login)
6. [Seller Uploads Product with Cloudinary Image (Multipart)](#6-seller-uploads-product-with-cloudinary-image)
7. [Admin Reviews & Approves Product](#7-admin-reviews--approves-product)
8. [Customer Browses Store Catalog](#8-customer-browses-store-catalog)
9. [Customer Places Order (JWT & Feign Email Resolution)](#9-customer-places-order)
10. [Payment Processing (Automatic Success/Failure Email)](#10-payment-processing)
11. [Password Reset Flow](#11-password-reset-flow)
12. [Notification Audit Logs](#12-notification-audit-logs)

---

## 1. Admin Authentication

### Request: Admin Login
- **Method**: `POST`
- **URL**: `http://localhost:8080/api/auth/login`
- **Headers**:
  - `Content-Type`: `application/json`
- **Body** (`raw JSON`):
```json
{
  "email": "admin@ecommerce.com",
  "password": "Admin@123"
}
```
- **Expected Response (Status: 200 OK)**:
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "role": "ADMIN",
  "userId": 1,
  "name": "Platform Admin",
  "status": "APPROVED"
}
```
> 💡 *Copy the `token` value and save it as your `ADMIN_TOKEN`.*

---

## 2. Customer Registration & Login

### Request 2.1: Customer Signup (Instant Approval)
- **Method**: `POST`
- **URL**: `http://localhost:8080/api/auth/signup`
- **Headers**:
  - `Content-Type`: `application/json`
- **Body** (`raw JSON`):
```json
{
  "name": "Jane Customer",
  "email": "customer@example.com",
  "password": "Password123"
}
```
- **Expected Response (Status: 201 Created)**:
```json
{
  "message": "User registered successfully",
  "userId": 2,
  "role": "CUSTOMER",
  "status": "APPROVED"
}
```

### Request 2.2: Customer Login
- **Method**: `POST`
- **URL**: `http://localhost:8080/api/auth/login`
- **Headers**:
  - `Content-Type`: `application/json`
- **Body** (`raw JSON`):
```json
{
  "email": "customer@example.com",
  "password": "Password123"
}
```
- **Expected Response (Status: 200 OK)**:
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "role": "CUSTOMER",
  "userId": 2,
  "name": "Jane Customer",
  "status": "APPROVED"
}
```
> 💡 *Copy this `token` as `CUSTOMER_TOKEN`.*

---

## 3. Seller Registration (Awaiting Approval)

### Request: Register as Seller
- **Method**: `POST`
- **URL**: `http://localhost:8080/api/auth/register-seller`
- **Headers**:
  - `Content-Type`: `application/json`
- **Body** (`raw JSON`):
```json
{
  "name": "Vinod Sutar",
  "email": "vinodsutar3881@gmail.com",
  "password": "SellerPassword123",
  "businessName": "Tech Gadgets Store",
  "phone": "+919876543210"
}
```
- **Expected Response (Status: 202 Accepted)**:
```json
{
  "message": "Seller registration submitted successfully. Your account is pending admin approval.",
  "userId": 3,
  "role": "SELLER",
  "status": "PENDING"
}
```
*(Notice: Status is PENDING. If the seller tries to login right now, login will return `403 Forbidden` with "Account is pending admin approval").*

---

## 4. Admin Approves Seller

### Request 4.1: View Pending Sellers
- **Method**: `GET`
- **URL**: `http://localhost:8080/api/admin/sellers/pending`
- **Headers**:
  - `Authorization`: `Bearer <ADMIN_TOKEN>`

### Request 4.2: Approve Seller
- **Method**: `PUT`
- **URL**: `http://localhost:8080/api/admin/sellers/3/approve`
- **Headers**:
  - `Authorization`: `Bearer <ADMIN_TOKEN>`
- **Expected Response (Status: 200 OK)**:
```json
{
  "message": "Seller approved successfully. They can now login.",
  "sellerId": "3",
  "sellerEmail": "vinodsutar3881@gmail.com",
  "newStatus": "APPROVED"
}
```
> 📬 **Automatic Email Triggered**: A congratulatory approval email with HTML styling and login link is automatically sent to `vinodsutar3881@gmail.com` via Gmail SMTP!

---

## 5. Seller Login

### Request: Seller Login
- **Method**: `POST`
- **URL**: `http://localhost:8080/api/auth/login`
- **Headers**:
  - `Content-Type`: `application/json`
- **Body** (`raw JSON`):
```json
{
  "email": "vinodsutar3881@gmail.com",
  "password": "SellerPassword123"
}
```
- **Expected Response (Status: 200 OK)**:
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "role": "SELLER",
  "userId": 3,
  "name": "Vinod Sutar",
  "status": "APPROVED"
}
```
> 💡 *Copy this `token` as `SELLER_TOKEN`.*

---

## 6. Seller Uploads Product with Cloudinary Image

### Request: Upload Product (Multipart Form-Data)
- **Method**: `POST`
- **URL**: `http://localhost:8080/api/products/upload`
- **Headers**:
  - `Authorization`: `Bearer <SELLER_TOKEN>`
  - `X-Seller-Id`: `3`
- **Body**: Select `form-data` in Postman:

| Key | Type | Value | Content-Type |
|---|---|---|---|
| `product` | **Text** | `{"name":"Mechanical Keyboard","description":"RGB Blue Switch Mechanical Gaming Keyboard","price":89.99,"stockQuantity":40,"category":"Electronics"}` | `application/json` |
| `image` | **File** | *(Select an image file: `.jpg`, `.png`, or `.webp`)* | *(auto)* |

> 📌 **Postman Tip for `product`**: Hover over the `product` key row, click the three dots on the right, select **"Show Content-Type"**, and type `application/json`.

- **Expected Response (Status: 201 Created)**:
```json
{
  "message": "Product submitted for admin approval. It will be visible in the store once approved.",
  "productId": "1",
  "approvalStatus": "PENDING",
  "imageUrl": "https://res.cloudinary.com/q8ujftai/image/upload/v1728564812/ecommerce-products/sample.jpg"
}
```

---

## 7. Admin Reviews & Approves Product

### Request 7.1: View Pending Products
- **Method**: `GET`
- **URL**: `http://localhost:8080/api/admin/products/pending`
- **Headers**:
  - `Authorization`: `Bearer <ADMIN_TOKEN>`

### Request 7.2: Approve Product
- **Method**: `PUT`
- **URL**: `http://localhost:8080/api/admin/products/1/approve`
- **Headers**:
  - `Authorization`: `Bearer <ADMIN_TOKEN>`
- **Expected Response (Status: 200 OK)**:
```json
{
  "message": "Product approved and is now live in the store.",
  "productId": "1",
  "approvalStatus": "APPROVED"
}
```
> 📬 **Automatic Email Triggered**: An approval notification is automatically dispatched to the seller's email address confirming their product is now live!

---

## 8. Customer Browses Store Catalog

### Request: Browse Approved Products
- **Method**: `GET`
- **URL**: `http://localhost:8080/api/products`
- **Headers**: None required (Public endpoint)
- **Expected Response (Status: 200 OK)**:
```json
[
  {
    "id": 1,
    "name": "Mechanical Keyboard",
    "description": "RGB Blue Switch Mechanical Gaming Keyboard",
    "price": 89.99,
    "stockQuantity": 40,
    "category": "Electronics",
    "sellerId": 3,
    "imageUrl": "https://res.cloudinary.com/q8ujftai/image/upload/v1728564812/ecommerce-products/sample.jpg",
    "approvalStatus": "APPROVED",
    "rejectionReason": null
  }
]
```

---

## 9. Customer Places Order

### Request: Place Order
- **Method**: `POST`
- **URL**: `http://localhost:8080/api/orders`
- **Headers**:
  - `Authorization`: `Bearer <CUSTOMER_TOKEN>`
  - `Content-Type`: `application/json`
- **Body** (`raw JSON`):
```json
{
  "userId": 2,
  "productId": 1,
  "quantity": 1,
  "amount": 89.99
}
```
- **What happens internally**:
  1. `order-service` calls `product-service` to deduct stock from `40` to `39`.
  2. `order-service` calls `payment-service` to process transaction.
  3. `order-service` extracts the customer email from the JWT (with fallback to `user-service` via OpenFeign).
  4. Once confirmed, `order-service` dispatches a receipt to `notification-service`.
- **Expected Response (Status: 200 OK)**:
```json
{
  "id": 1,
  "userId": 2,
  "productId": 1,
  "quantity": 1,
  "amount": 89.99,
  "status": "CONFIRMED"
}
```
> 📬 **Automatic Email Triggered**: An HTML Order Confirmation receipt is sent to `customer@example.com`!

---

## 10. Payment Processing

### Request: Direct Payment Event Trigger
- **Method**: `POST`
- **URL**: `http://localhost:8080/api/notify/payment-event`
- **Headers**:
  - `Content-Type`: `application/json`
- **Body** (`raw JSON`):
```json
{
  "orderId": 1,
  "amount": 89.99,
  "status": "SUCCESS",
  "customerEmail": "vinodsutar3881@gmail.com",
  "transactionId": "TXN-98472-ONLINE"
}
```
> 📬 **Automatic Email Triggered**: A styled payment confirmation receipt is delivered to the customer!

---

## 11. Password Reset Flow

### Request: Forgot Password
- **Method**: `POST`
- **URL**: `http://localhost:8080/api/notify/forgot-password`
- **Headers**:
  - `Content-Type`: `application/json`
- **Body** (`raw JSON`):
```json
{
  "email": "vinodsutar3881@gmail.com",
  "resetToken": "SECURE-TOKEN-84729"
}
```
- **Expected Response (Status: 200 OK)**:
```json
"Password reset email dispatched."
```
> 📬 **Automatic Email Triggered**: A password reset instruction email with token and 15-minute expiration warning is delivered to the recipient.

---

## 12. Notification Audit Logs

### Request: View All Notifications
- **Method**: `GET`
- **URL**: `http://localhost:8080/api/notify/admin/all`
- **Expected Response (Status: 200 OK)**: Returns full history of all order events, seller requests, and product approvals.

---

## 🚀 How to Start the Services

### Option A: Using Docker Compose
In your project directory:
```bash
docker compose up -d --build
```
All containers will start in proper order:
1. Databases (`mysql-user`, `mysql-product`, `mysql-order`, `mysql-payment`)
2. `eureka-server` (port 8761)
3. `api-gateway` (port 8080)
4. `user-service`, `product-service`, `order-service`, `payment-service`, `notification-service`

### Option B: Running Locally with Maven
If you prefer running locally without Docker:
1. Ensure your local MySQL instance is running on port 3306.
2. In separate terminal tabs, run:
   - `.\mvnw.cmd spring-boot:run` in `eureka-server`
   - `.\mvnw.cmd spring-boot:run` in `api-gateway`
   - `.\mvnw.cmd spring-boot:run` in `user-service`
   - `.\mvnw.cmd spring-boot:run` in `product-service`
   - `.\mvnw.cmd spring-boot:run` in `order-service`
   - `.\mvnw.cmd spring-boot:run` in `payment-service`
   - `.\mvnw.cmd spring-boot:run` in `notification-service`
