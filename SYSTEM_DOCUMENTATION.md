# E-Commerce Microservices Platform
## Complete System Documentation

> **Version**: 1.0.0 · **Phase**: 3B Complete · **Java**: 17 · **Spring Boot**: 3.3.4

---

## 1. Project Overview

A production-ready **E-Commerce platform** built with Spring Boot 3.3.4 microservices. Supports three roles — **Customer**, **Seller**, **Admin** — across a complete shopping lifecycle.

### Core Capabilities
| Capability | Details |
|---|---|
| User Management | Register, login (BCrypt), JWT auth, role-based access |
| Product Catalog | Seller upload → Admin approval → Public store → Advanced search |
| Shopping Cart | Persistent cart with multi-product support |
| Coupon Engine | Percentage & flat discounts, expiry, usage limits |
| Checkout | Atomic checkout with stock reservation, distributed Redis locks |
| Order Management | Full lifecycle, status tracking, cancellation |
| Payment Processing | Dummy gateway (Razorpay-ready), retry on failure |
| Notifications | Gmail SMTP via async Kafka |
| Analytics | Real-time KPI dashboard via Kafka streams |
| Audit Trail | Complete event audit log |
| Security | JWT, BCrypt, Rate limiting, Security headers |

---

## 2. Architecture Diagram

```
                    ┌─────────────────────────────┐
                    │         API Gateway :8080    │
                    │   Rate Limiting · Headers    │
                    └──────────────┬──────────────┘
                                   │ (Eureka lb://)
    ┌───────────┬──────────┬────────┴──────┬──────────┬────────────┐
    ▼           ▼          ▼               ▼          ▼            ▼
user-svc  product-svc  cart-svc      order-svc  payment-svc  coupon-svc
:8081      :8082        :8086          :8083       :8084        :8088
    │           │                        │           │
    └───────────┴──────── Kafka :9092 ───┴───────────┘
                            │
                 ┌──────────┼────────────┐
                 ▼          ▼            ▼
           notif-svc   analytics    audit-svc
            :8085        :8091        :8090

        Redis :6379  ← Cache + Rate Limit + Locks
        Eureka :8761 ← Service Discovery
```

---

## 3. Technology Stack

| Layer | Technology |
|---|---|
| Language | Java 17 |
| Framework | Spring Boot 3.3.4 |
| Service Discovery | Netflix Eureka |
| API Gateway | Spring Cloud Gateway |
| Messaging | Apache Kafka 7.5 |
| Cache & Lock | Redis 7 Alpine |
| Database | MySQL 8.0 (per-service) |
| Security | Spring Security + JJWT 0.12.6 + BCrypt |
| Resilience | Resilience4j |
| Image Storage | Cloudinary |
| Email | Gmail SMTP |
| Documentation | SpringDoc OpenAPI |
| Containerization | Docker + Docker Compose |

---

## 4. Microservices Reference

### Ports & Databases
| Service | Port | Database | DB Port |
|---|---|---|---|
| eureka-server | 8761 | — | — |
| api-gateway | 8080 | — | — |
| user-service | 8081 | user_db | 3307 |
| product-service | 8082 | product_db | 3308 |
| order-service | 8083 | order_db | 3309 |
| payment-service | 8084 | payment_db | 3310 |
| notification-service | 8085 | — | — |
| cart-service | 8086 | cart_db | 3311 |
| address-service | 8087 | address_db | 3312 |
| coupon-service | 8088 | coupon_db | 3313 |
| checkout-service | 8089 | — | — |
| audit-service | 8090 | audit_db | 3314 |
| analytics-service | 8091 | analytics_db | 3315 |

---

## 5. API Gateway Routing & Rate Limits

| Path Pattern | Target | Rate Limit |
|---|---|---|
| `/api/auth/**` | user-service | **5 req/s** (brute-force protection) |
| `/api/coupons/**` | coupon-service | **10 req/s** (abuse prevention) |
| `/api/checkout/**` | checkout-service | **5 req/s** (duplicate order prevention) |
| `/api/products/**` | product-service | 100 req/s |
| `/api/orders/**` | order-service | 100 req/s |
| `/api/payments/**` | payment-service | 100 req/s |
| `/api/cart/**` | cart-service | 100 req/s |
| `/api/analytics/**` | analytics-service | 100 req/s |
| `/api/audit/**` | audit-service | 100 req/s |
| (all others) | respective service | 100 req/s |

**Security Headers on ALL responses:**
`X-Content-Type-Options`, `X-Frame-Options: DENY`, `X-XSS-Protection`,
`Strict-Transport-Security`, `Content-Security-Policy`, `Cache-Control: no-store`

---

## 6. Kafka Event Architecture

| Topic | Producer | Consumer(s) |
|---|---|---|
| `order-created` | order-service | notification, analytics |
| `order-cancelled` | order-service | notification |
| `payment-success` | payment-service | notification, analytics, order |
| `payment-failed` | payment-service | notification, analytics, order |
| `seller-registered` | user-service | notification (admin alert) |
| `seller-approved` | user-service | notification (seller email) |
| `product-approved` | product-service | notification |
| `coupon-used` | coupon-service | analytics |
| `inventory-updated` | product-service | analytics |
| `audit-events` | all services | audit-service |
| `*.dlq` | retry mechanism | DLQ consumers |

**Reliability:** Idempotent producers, acks=all, retry=3, Dead Letter Queue (DLQ), idempotent consumers.

---

## 7. Redis Cache Strategy

| Cache | Key | TTL | Eviction Trigger |
|---|---|---|---|
| `products` | `all` | 10 min | Product approved/rejected/created |
| `product` | `{id}` | 30 min | Product updated/deleted |
| `coupons` | `{code}` | 5 min | Coupon updated/used |
| `orders` | `user_{id}` | 15 min | Order created/cancelled |
| **Dist. Lock** | `checkout:lock:{userId}` | 30s | Released after checkout |

---

## 8. Security Architecture

### JWT Claims
```json
{
  "sub": "user@example.com",
  "role": "CUSTOMER",
  "userId": 42,
  "status": "APPROVED",
  "iat": 1234567890,
  "exp": 1234603890
}
```

### Authorization Matrix
| Resource | CUSTOMER | SELLER | ADMIN |
|---|---|---|---|
| Register/Login | ✅ | ✅ | ✅ |
| Browse & search products | ✅ | ✅ | ✅ |
| Upload product | ❌ | ✅ | ✅ |
| Approve product/seller | ❌ | ❌ | ✅ |
| Cart/Checkout/Orders | ✅ | ✅ | ✅ |
| All orders / audit | ❌ | ❌ | ✅ |
| Analytics | ❌ | ❌ | ✅ |

---

## 9. Complete Checkout Flow

```
1. POST /api/checkout/initiate {userId, addressId, couponCode}
2. Redis lock acquired: checkout:lock:{userId} (30s TTL)
3. Feign → cart-service: get cart items
4. Feign → product-service: validate stock & price per item
5. Feign → coupon-service: validate coupon (if provided)
6. Feign → product-service: reduce stock (@Version optimistic lock)
7. Feign → order-service: create order (status=PENDING)
8. Feign → payment-service: process payment
   ├── SUCCESS → order CONFIRMED → Kafka: order-created + payment-success
   │            → cart cleared → lock released → 200 OK
   └── FAILED  → restore stock → order PAYMENT_FAILED
               → Kafka: payment-failed → lock released → 402
```

---

## 10. Deployment Guide

### Docker Quick Start
```bash
# 1. Setup .env
cp .env.example .env  # Edit with Cloudinary + Gmail credentials

# 2. Build all JARs
for dir in user-service product-service cart-service address-service \
           coupon-service checkout-service order-service payment-service \
           notification-service audit-service analytics-service \
           api-gateway eureka-server; do
  (cd $dir && ../mvnw.cmd clean package -DskipTests -q)
done

# 3. Start everything
docker-compose up -d

# 4. Verify
docker-compose ps
curl http://localhost:8761  # Eureka
curl http://localhost:8080/actuator/health  # Gateway

# 5. Default credentials
# Admin: admin@ecommerce.com / Admin@123
# Test customer: vinod@gmail.com / Test@1234
```

### Local Development
```bash
# Start only infrastructure
docker-compose up -d mysql-user redis zookeeper kafka eureka-server

# Run a service
cd user-service && ../mvnw.cmd spring-boot:run
```

---

## 11. Environment Variables (`.env`)

```env
CLOUDINARY_CLOUD_NAME=your_cloud_name
CLOUDINARY_API_KEY=your_api_key
CLOUDINARY_API_SECRET=your_api_secret
MAIL_USERNAME=your@gmail.com
MAIL_PASSWORD=your_app_password
```

---

## 12. Future Enhancements

| Feature | Priority |
|---|---|
| Elasticsearch for product search | High |
| JWT Refresh Tokens | High |
| Razorpay/Stripe integration | High |
| Distributed Tracing (Zipkin) | Medium |
| Prometheus + Grafana | Medium |
| Kubernetes / Helm | Medium |
| React Customer Storefront | Medium |
| GraphQL API Gateway | Low |
