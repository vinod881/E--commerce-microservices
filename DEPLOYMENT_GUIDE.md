# AuraMart Enterprise E-Commerce Platform
## Production Deployment, Verification & Run Guide

> **Enterprise Architecture**: 12 Spring Boot 3.3.4 Java 17 Microservices + Next.js 16 (App Router) Frontend + Redis + Kafka + MySQL

---

## 1. Quick Start Commands

### A. Run Entire Backend & Infrastructure (One Command)
Make sure Docker Desktop is running, then execute from the project root:
```bash
docker-compose up -d --build
```
This starts:
- **MySQL Cluster** (`3306`)
- **Apache Kafka + Zookeeper** (`9092`, `2181`)
- **Redis Cache & Redisson Locks** (`6379`)
- **Eureka Service Registry** (`8761`)
- **API Gateway** (`8080`)
- **User Service** (`8081`)
- **Product Service** (`8082`)
- **Cart Service** (`8083`)
- **Order Service** (`8084`)
- **Payment Service** (`8085`)
- **Notification Service** (`8086`)
- **Coupon Service** (`8087`)
- **Address Service** (`8088`)
- **Checkout Service** (`8089`)
- **Audit Service** (`8090`)
- **Analytics Service** (`8091`)

### B. Run Frontend Application (One Command)
From the project root:
```bash
cd frontend
npm run dev
```
Open **[http://localhost:3000](http://localhost:3000)** in your browser.

---

## 2. Seeded User & Merchant Credentials

| Role | Email | Password | Access Portal |
| :--- | :--- | :--- | :--- |
| **System Admin** | `admin@ecommerce.com` | `Test@1234` | `/admin` |
| **Verified Merchant** | `seller@soundwave.in` | `Test@1234` | `/seller` |
| **Customer** | `customer@example.com` | `Test@1234` | `/login` |

---

## 3. Production Local Endpoints

- **Frontend App**: [http://localhost:3000](http://localhost:3000)
- **API Gateway**: [http://localhost:8080/api](http://localhost:8080/api)
- **Eureka Registry Console**: [http://localhost:8761](http://localhost:8761)
- **Actuator Health Probe**: [http://localhost:8080/actuator/health](http://localhost:8080/actuator/health)
