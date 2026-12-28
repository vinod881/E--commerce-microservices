# E-Commerce Microservices: Master Architecture, Implementation & Execution Guide

**Project Name:** `ecommerce-microservices`  
**Target Roles:** Senior Java Developer / Backend Engineer (Fintech & Banking Ready)  
**Core Technologies:** Java 17, Spring Boot 3.3.4, Spring Cloud 2023.0.3, Spring Data JPA, OpenFeign, Spring Cloud Gateway, Netflix Eureka Server, Spring Security, JWT (jjwt 0.12.6), MySQL 8.0, Docker Compose.

---

## 1. Executive Summary & What Has Been Done

All 7 microservices have been fully scaffolded, coded, and configured with complete business logic, repositories, entities, REST controllers, inter-service Feign clients, and infrastructure configuration:

1. **[eureka-server](file:///c:/Users/vinod/Downloads/ecommerce-microservices/eureka-server)**:
   - Configured with `@EnableEurekaServer`.
   - Standalone registry on port `8761` (`register-with-eureka: false`, `fetch-registry: false`).
2. **[api-gateway](file:///c:/Users/vinod/Downloads/ecommerce-microservices/api-gateway)**:
   - Spring Cloud Gateway running on port `8080`.
   - Dynamic Eureka service discovery load balancing (`lb://`) configured for User, Product, Order, Payment, and Notification services.
3. **[user-service](file:///c:/Users/vinod/Downloads/ecommerce-microservices/user-service)**:
   - Port `8081`, database `user_db`.
   - Complete `User` entity, `UserRepository`, and Spring Security filter chain.
   - JWT authentication via `jjwt` 0.12.6 with HS256 HMAC-SHA key derivation.
   - Endpoints: `POST /api/auth/signup`, `POST /api/auth/login`, and JWT-protected `GET /api/users/profile`.
4. **[product-service](file:///c:/Users/vinod/Downloads/ecommerce-microservices/product-service)**:
   - Port `8082`, database `product_db`.
   - `Product` entity (id, name, description, price, stockQuantity, category).
   - CRUD endpoints plus atomic transactional endpoints:
     - `PUT /api/products/{id}/reduce-stock?qty={qty}` (Atomically decrements stock if sufficient).
     - `PUT /api/products/{id}/restore-stock?qty={qty}` (Compensating action to roll back stock).
5. **[order-service](file:///c:/Users/vinod/Downloads/ecommerce-microservices/order-service)**:
   - Port `8083`, database `order_db`.
   - `Order` entity (id, userId, productId, quantity, amount, status).
   - OpenFeign clients: `ProductClient`, `PaymentClient`, `NotificationClient`.
   - **Distributed Saga Orchestrator**: Manages order placement lifecycle with compensating rollback if downstream payment fails.
   - Endpoints: `POST /api/orders`, `GET /api/orders/{id}`, `GET /api/orders/user/{userId}`.
6. **[payment-service](file:///c:/Users/vinod/Downloads/ecommerce-microservices/payment-service)**:
   - Port `8084`, database `payment_db`.
   - `Payment` entity (id, orderId, amount, status).
   - Simulates realistic payment gateway behavior (~90% `SUCCESS`, 10% `FAILED`).
   - Endpoint: `POST /api/payments?orderId={id}&amount={amount}`.
7. **[notification-service](file:///c:/Users/vinod/Downloads/ecommerce-microservices/notification-service)**:
   - Port `8085`, stateless (no DB).
   - Slf4j Logger implementation for order confirmation auditing.
   - Endpoint: `POST /api/notify?orderId={id}&message={message}`.
8. **[docker-compose.yml](file:///c:/Users/vinod/Downloads/ecommerce-microservices/docker-compose.yml)**:
   - Multi-container orchestration for all 7 services + 4 MySQL databases on private bridge network `ecommerce-network`.
   - Explicit `depends_on` startup ordering (MySQL DBs start before microservices, Eureka starts before gateway and clients).
9. **Recent Critical Fixes Applied**:
   - Fixed misplaced `pom.xml` in `order-service` and `user-service` (they were nested inside package directories; moved to project roots).

---

## 2. Service Matrix & Configuration Details

| Service | Port | Database | Primary Dependencies | Key Files |
|---|---|---|---|---|
| **eureka-server** | `8761` | None | Spring Cloud Eureka Server | [EurekaServerApplication.java](file:///c:/Users/vinod/Downloads/ecommerce-microservices/eureka-server/src/main/java/com/ecommerce/eurekaserver/EurekaServerApplication.java), [application.yml](file:///c:/Users/vinod/Downloads/ecommerce-microservices/eureka-server/src/main/resources/application.yml) |
| **api-gateway** | `8080` | None | Spring Cloud Gateway, Eureka Client | [ApiGatewayApplication.java](file:///c:/Users/vinod/Downloads/ecommerce-microservices/api-gateway/src/main/java/com/ecommerce/apigateway/ApiGatewayApplication.java), [application.yml](file:///c:/Users/vinod/Downloads/ecommerce-microservices/api-gateway/src/main/resources/application.yml) |
| **user-service** | `8081` | `user_db` (3307 inside docker / 3306 local) | Spring Web, JPA, Security, JJWT 0.12.6, MySQL | [AuthController.java](file:///c:/Users/vinod/Downloads/ecommerce-microservices/user-service/src/main/java/com/ecommerce/userservice/controller/AuthController.java), [SecurityConfig.java](file:///c:/Users/vinod/Downloads/ecommerce-microservices/user-service/src/main/java/com/ecommerce/userservice/config/SecurityConfig.java), [JwtUtil.java](file:///c:/Users/vinod/Downloads/ecommerce-microservices/user-service/src/main/java/com/ecommerce/userservice/security/JwtUtil.java) |
| **product-service**| `8082` | `product_db` (3308 inside docker / 3306 local)| Spring Web, JPA, MySQL, Eureka Client | [ProductController.java](file:///c:/Users/vinod/Downloads/ecommerce-microservices/product-service/src/main/java/com/ecommerce/productservice/controller/ProductController.java), [ProductService.java](file:///c:/Users/vinod/Downloads/ecommerce-microservices/product-service/src/main/java/com/ecommerce/productservice/service/ProductService.java) |
| **order-service** | `8083` | `order_db` (3309 inside docker / 3306 local) | Spring Web, JPA, OpenFeign, MySQL, Eureka Client | [OrderService.java](file:///c:/Users/vinod/Downloads/ecommerce-microservices/order-service/src/main/java/com/ecommerce/orderservice/service/OrderService.java), [OrderController.java](file:///c:/Users/vinod/Downloads/ecommerce-microservices/order-service/src/main/java/com/ecommerce/orderservice/controller/OrderController.java), [ProductClient.java](file:///c:/Users/vinod/Downloads/ecommerce-microservices/order-service/src/main/java/com/ecommerce/orderservice/client/ProductClient.java) |
| **payment-service**| `8084` | `payment_db` (3310 inside docker / 3306 local)| Spring Web, JPA, MySQL, Eureka Client | [PaymentController.java](file:///c:/Users/vinod/Downloads/ecommerce-microservices/payment-service/src/main/java/com/ecommerce/paymentservice/controller/PaymentController.java), [PaymentService.java](file:///c:/Users/vinod/Downloads/ecommerce-microservices/payment-service/src/main/java/com/ecommerce/paymentservice/service/PaymentService.java) |
| **notification-service**| `8085`| None | Spring Web, Eureka Client | [NotificationController.java](file:///c:/Users/vinod/Downloads/ecommerce-microservices/notification-service/src/main/java/com/ecommerce/notificationservice/controller/NotificationController.java) |

---

## 3. Core Saga Workflow (Compensating Transactions)

In distributed microservices, a single database transaction across services is an anti-pattern. We implement an **Orchestration Saga**:

```
               ┌───────────────────────┐
               │    Client Request     │
               │ POST /api/orders      │
               └──────────┬────────────┘
                          │
                          ▼
               ┌───────────────────────┐
               │     Order Service     │
               │  status = PROCESSING  │
               └──────────┬────────────┘
                          │
     ┌────────────────────┴────────────────────┐
     ▼                                         │
[Step 1: Reduce Stock]                         │
ProductClient.reduceStock(productId, qty)      │
     │                                         │
     ├─► [Failure / Insufficient Stock]        │
     │      ├─► Order.status = OUT_OF_STOCK    │
     │      └─► Return immediately to Client   │
     │                                         │
     └─► [Success: Stock Decremented]          │
                          │                    │
                          ▼                    │
             [Step 2: Process Payment]         │
             PaymentClient.processPayment(...) │
                          │                    │
     ┌────────────────────┴───────────────┐    │
     │                                    │    │
[Payment Fails (10% sim / down)]    [Payment Succeeds (90%)]
     │                                    │
     ▼                                    ▼
[Step 3: COMPENSATING ACTION]       [Step 4: Confirm Order]
ProductClient.restoreStock(prod, qty)Order.status = CONFIRMED
     │                                    │
     ▼                                    ▼
Order.status = FAILED               NotificationClient.sendNotification()
     │                                    │
     ▼                                    ▼
Return Failed Order to Client       Return Confirmed Order to Client
```

---

## 4. End-to-End API Verification Guide

All calls can be routed directly through the **API Gateway** (`http://localhost:8080`) or made to individual services directly.

### 1. Register & Login User (User Service)
```bash
# Signup
curl -X POST http://localhost:8080/api/auth/signup \
  -H "Content-Type: application/json" \
  -d '{"name": "Vinod Sutar", "email": "vinod@example.com", "password": "password123", "role": "CUSTOMER"}'

# Login (Returns JWT Token)
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email": "vinod@example.com", "password": "password123"}'
```

### 2. Manage Products (Product Service)
```bash
# Create Product
curl -X POST http://localhost:8080/api/products \
  -H "Content-Type: application/json" \
  -d '{"name": "Mechanical Keyboard", "description": "RGB Backlit", "price": 99.99, "stockQuantity": 15, "category": "Electronics"}'

# Get Products
curl http://localhost:8080/api/products
```

### 3. Place Order & Trigger Saga Flow (Order Service)
```bash
# Place Order (Triggers Product -> Payment -> Compensation or Confirm -> Notification)
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{"userId": 1, "productId": 1, "quantity": 2, "amount": 199.98}'

# View Order History for User
curl http://localhost:8080/api/orders/user/1
```

---

## 5. Startup & Execution Instructions

### Option A: Running via Docker Compose
From the project root:
```bash
docker compose up -d
```
All containers will boot in proper sequence:
1. `mysql-user`, `mysql-product`, `mysql-order`, `mysql-payment` (Databases)
2. `eureka-server` (Service Discovery)
3. `api-gateway`, `user-service`, `product-service`, `order-service`, `payment-service`, `notification-service`

Check running containers:
```bash
docker ps
```
Eureka Dashboard is accessible at: `http://localhost:8761`.

### Option B: Running Locally (Individual IDE/Terminal)
Start services in the following order:
1. Ensure MySQL is running locally on port `3306` with databases created: `user_db`, `product_db`, `order_db`, `payment_db`.
2. Start `eureka-server`: `mvn spring-boot:run`
3. Start `product-service`, `payment-service`, `notification-service`, `user-service`.
4. Start `order-service`.
5. Start `api-gateway`.



- Shopping Cart Service
- Inventory Service
- Review & Rating Service
- Coupon Service
- Email Service
- Image Upload Service (Cloudinary or S3)
- Search Service
- Analytics Dashboard
These are optional and not