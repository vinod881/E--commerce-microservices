# 📘 Complete Microservices Guide & End-to-End User Journey

**Project:** `ecommerce-microservices`  
**Purpose:** A clear, complete explanation of how all 7 microservices work, what happens under the hood, and what the end-user does at every stage.

---

## 📑 Table of Contents
1. [High-Level Overview (The Big Picture)](#1-high-level-overview-the-big-picture)
2. [The 7 Microservices Explained (Role by Role)](#2-the-7-microservices-explained-role-by-role)
3. [The Complete User Journey (What the User Does)](#3-the-complete-user-journey-what-the-user-does)
4. [Under the Hood: Behind-the-Scenes Deep Dive](#4-under-the-hood-behind-the-scenes-deep-dive)
5. [The Saga Pattern & Compensating Transactions Explained](#5-the-saga-pattern--compensating-transactions-explained)
6. [Interview Guide: How to Explain This Project in 2 Minutes](#6-interview-guide-how-to-explain-this-project-in-2-minutes)

---

## 1. High-Level Overview (The Big Picture)

In a traditional monolithic application, everything (users, catalog, checkout, billing, emails) lives in one giant codebase sharing a single database. If one part crashes or gets heavy traffic, the entire system slows down or fails.

In this **Microservices Architecture**:
- Every business domain has its own independent Spring Boot service.
- Each service has its own dedicated MySQL database (**Database-per-Service pattern**). No service can directly query another service's database.
- Services communicate over HTTP REST using **OpenFeign** clients.
- Dynamic service discovery is powered by **Netflix Eureka**.
- A single entry point (**Spring Cloud Gateway**) protects and routes all client traffic.

---

## 2. The 7 Microservices Explained (Role by Role)

### 1. Eureka Server (Port: `8761`) — *"The Phonebook / Registry"*
* **Why it exists:** In microservices, services can scale up to multiple instances with changing IP addresses and ports. Hardcoding URLs like `http://192.168.1.50:8082` is fragile and breaks easily.
* **What it does:** Every microservice boots up and registers its name (e.g., `product-service`) and network location with Eureka. When `order-service` needs to talk to `product-service`, it asks Eureka: *"Where is product-service right now?"* Eureka provides the address automatically.
* **Database:** None. It is a stateless in-memory registry.

---

### 2. API Gateway (Port: `8080`) — *"The Front Door / Receptionist"*
* **Why it exists:** The frontend/client should never need to know about 7 different ports (`8081`, `8082`, `8083`, etc.). It only talks to one single URL: `http://localhost:8080`.
* **What it does:**
  - Receives incoming requests and inspects the URL path.
  - Dynamically routes requests to the right service using Eureka names (`lb://user-service`, `lb://product-service`, etc.).
  - Distributes traffic evenly if multiple instances of a service are running.
* **Database:** None. Pure reverse proxy and routing engine.

---

### 3. User Service (Port: `8081`) — *"The Security Gatekeeper"*
* **Why it exists:** Handles user registration, credentials security, and token generation.
* **What it does:**
  - **Signup (`POST /api/auth/signup`):** Creates new users in `user_db` with email, name, role, and password.
  - **Login (`POST /api/auth/login`):** Verifies email/password. On valid login, generates a signed **JWT (JSON Web Token)** that expires in 10 hours.
  - **Profile (`GET /api/users/profile`):** Validates the Bearer JWT token from the `Authorization` header and returns the user's profile information.
* **Database:** `user_db` (MySQL).

---

### 4. Product Service (Port: `8082`) — *"The Warehouse & Inventory Manager"*
* **Why it exists:** Manages product catalog information, prices, and stock inventory.
* **What it does:**
  - Allows admins to create, read, update, and delete products (`GET/POST/PUT/DELETE /api/products`).
  - **Stock Deduction (`PUT /api/products/{id}/reduce-stock?qty={n}`):** Atomically checks if `stockQuantity >= qty`. If yes, reduces stock and returns `200 OK`. If no, returns `400 Bad Request`.
  - **Stock Restoration (`PUT /api/products/{id}/restore-stock?qty={n}`):** Adds the quantity back to stock if a downstream payment fails (Compensating action).
* **Database:** `product_db` (MySQL).

---

### 5. Order Service (Port: `8083`) — *"The Brain & Saga Coordinator"*
* **Why it exists:** The central orchestrator that guides a customer from order creation to final confirmation.
* **What it does:**
  - Coordinates the entire multi-step purchase flow.
  - Talks to `product-service` using `ProductClient` (Feign).
  - Talks to `payment-service` using `PaymentClient` (Feign).
  - Talks to `notification-service` using `NotificationClient` (Feign).
  - Manages order statuses: `PROCESSING` ➔ `OUT_OF_STOCK` / `FAILED` / `CONFIRMED`.
  - Triggers compensating rollbacks if anything fails in the middle of the order.
* **Database:** `order_db` (MySQL).

---

### 6. Payment Service (Port: `8084`) — *"The Payment Terminal"*
* **Why it exists:** Simulates a real-world third-party payment gateway (like Stripe, PayPal, or Razorpay).
* **What it does:**
  - Accepts payment requests (`POST /api/payments?orderId={id}&amount={n}`).
  - Simulates real-world bank network conditions:
    - **~90% of requests:** returns `SUCCESS`.
    - **~10% of requests:** returns `FAILED` (insufficient funds, expired card, bank timeout).
  - Persists payment audit records in `payment_db`.
* **Database:** `payment_db` (MySQL).

---

### 7. Notification Service (Port: `8085`) — *"The Messenger / Auditor"*
* **Why it exists:** In real systems, when an order completes, confirmation emails or SMS messages are dispatched.
* **What it does:**
  - Receives confirmation requests (`POST /api/notify?orderId={id}&message={text}`).
  - Uses an SLF4J logger to record confirmed order notifications to server logs without blocking the order flow.
* **Database:** None. Stateless logging service.

---

## 3. The Complete User Journey (What the User Does)

Here is exactly what a user experiences when using this platform:

```
Step 1: User Signs Up
         │
         ▼
Step 2: User Logs In (Receives JWT Token)
         │
         ▼
Step 3: User Browses Catalog (Views Products & Stock)
         │
         ▼
Step 4: User Places an Order (Calls POST /api/orders)
         │
         ├─────────────────────────────────────────┐
         ▼                                         ▼
   Scenario A: Success Path                 Scenario B: Failure Paths
   • Stock exists                           • Out of stock  OR
   • Payment succeeds                       • Payment declined
   • Order CONFIRMED                        • Stock restored automatically
   • Notification logged                    • Order marked FAILED
```

---

### Step 1: User Signs Up
The user submits their name, email, and password.
- **User Action:** Submits signup form / request to `POST http://localhost:8080/api/auth/signup`.
- **System Action:** `user-service` checks if the email already exists in `user_db`. If not, stores the user and responds with `"User registered successfully"`.

### Step 2: User Logs In
The user enters their email and password.
- **User Action:** Sends credentials to `POST http://localhost:8080/api/auth/login`.
- **System Action:** `user-service` verifies password. Generates a signed cryptographic JWT token and sends it back to the user.
- **What User Does With Token:** Stores token in frontend headers (`Authorization: Bearer <token>`) for all subsequent secure requests.

### Step 3: User Browses Available Products
The user views the catalog to see items and prices.
- **User Action:** Sends request to `GET http://localhost:8080/api/products`.
- **System Action:** `api-gateway` routes call to `product-service`. Product service queries `product_db` and returns product details (ID, name, price, stockQuantity).

### Step 4: User Places an Order
The user selects a product (e.g., Product ID `1`), chooses a quantity (e.g., `2`), and clicks "Place Order".
- **User Action:** Sends order request:
  ```json
  POST http://localhost:8080/api/orders
  {
    "userId": 1,
    "productId": 1,
    "quantity": 2,
    "amount": 199.98
  }
  ```

---

## 4. Under the Hood: Behind-the-Scenes Deep Dive

When the user calls `POST /api/orders`, a sequence of events happens across multiple services in milliseconds:

### 🟢 Scenario 1: The Happy Path (Everything Succeeds)
1. **Order Creation:** `order-service` writes an order record to `order_db` with status `PROCESSING`.
2. **Stock Reservation:** `order-service` calls `product-service` (`PUT /api/products/1/reduce-stock?qty=2`).
   - `product-service` verifies stock: has 15 in stock, deducts 2, updates stock to 13.
   - Responds: `200 OK - "Stock reduced successfully"`.
3. **Payment Processing:** `order-service` calls `payment-service` (`POST /api/payments?orderId=1&amount=199.98`).
   - `payment-service` processes payment. `Math.random()` resolves to `< 0.90`.
   - Records payment record in `payment_db` with status `SUCCESS`.
   - Responds: `200 OK - "SUCCESS"`.
4. **Order Confirmation:** `order-service` updates order status in `order_db` to `CONFIRMED`.
5. **Notification:** `order-service` calls `notification-service` (`POST /api/notify`).
   - `notification-service` logs: `Notification sent for Order ID 1: Order 1 confirmed successfully!`.
6. **Response:** User receives the confirmed order JSON with status `"CONFIRMED"`.

---

### 🔴 Scenario 2: Out of Stock Path
1. `order-service` writes initial order with status `PROCESSING`.
2. `order-service` calls `product-service` to reduce stock.
3. `product-service` discovers available stock is `0` (or less than requested quantity).
4. `product-service` returns `400 Bad Request - Insufficient stock`.
5. `order-service` immediately catches this, updates order status to `OUT_OF_STOCK`, and saves to `order_db`.
6. **Payment service is NEVER called.** The customer is not charged.
7. User receives order JSON with status `"OUT_OF_STOCK"`.

---

### 🟡 Scenario 3: Payment Fails ➔ The Compensating Saga Action
*This is the most critical distributed transaction scenario.*
1. `order-service` writes initial order with status `PROCESSING`.
2. `order-service` calls `product-service` to reduce stock.
3. `product-service` successfully reduces stock from 10 to 8.
4. `order-service` calls `payment-service`.
5. `payment-service` simulation triggers a failure (`FAILED` status) or bank timeout.
6. **The Problem:** Stock was already reduced, but the customer's payment failed. If we do nothing, the warehouse is missing 2 items that were never bought!
7. **The Solution (Compensating Transaction):**
   - `order-service` immediately detects payment failure.
   - It fires a compensating call back to `product-service`:  
     `PUT /api/products/1/restore-stock?qty=2`.
   - `product-service` adds the 2 items back to inventory (stock returns from 8 to 10).
   - `order-service` updates order status to `FAILED`.
8. User receives order JSON with status `"FAILED"` and is told payment did not go through. Stock remains intact and accurate.

---

## 5. The Saga Pattern & Compensating Transactions Explained

### Why not use traditional `@Transactional`?
In a monolithic application, you wrap database calls in `@Transactional`. If an exception occurs, the database automatically rolls back everything via ACID properties.

However, in microservices:
- `product-service` has its own MySQL database (`product_db`).
- `order-service` has its own MySQL database (`order_db`).
- `payment-service` has its own MySQL database (`payment_db`).

A single ACID database transaction **cannot span across multiple HTTP network boundaries and separate databases**.

### How we solved it:
We implemented an **Orchestration Saga**:
- `order-service` acts as the orchestrator.
- For every forward action (e.g., `reduceStock`), we built an opposite **Compensating Action** (e.g., `restoreStock`).
- If any downstream step fails, the orchestrator triggers the compensating action to restore distributed consistency.

---

## 6. Interview Guide: How to Explain This Project in 2 Minutes

When an interviewer asks: *"Can you walk me through your microservices project?"*, here is the concise structure to use:

> *"I designed and built an e-commerce backend platform consisting of 7 microservices using Spring Boot 3, Java 17, Spring Cloud, and MySQL.*
>
> *For infrastructure and discovery, I used **Netflix Eureka** for service registration and **Spring Cloud Gateway** as the single entry point for client routing.*
>
> *Security is handled by a dedicated **User Service** using stateless JWT authentication with modern JJWT.*
>
> *The core technical highlight of the architecture is how I handled distributed consistency during order checkout. Since each service owns its own database, traditional database transactions cannot span across services. I implemented the **Saga Pattern with Compensating Transactions**.*
>
> *When an order is submitted, the Order Service coordinates calls via **OpenFeign**: it first reserves inventory in the Product Service. Then it triggers the Payment Service. If the payment fails, the Order Service executes a compensating REST call to the Product Service to restore the reserved stock, ensuring eventual consistency without distributed locks.*
>
> *The entire system is containerized with **Docker Compose**, running all 7 services and 4 isolated MySQL database containers."*
