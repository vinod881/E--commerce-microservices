# GMAIL SMTP & NOTIFICATION SETUP OVERVIEW

This document outlines how the Gmail SMTP integration, credentials protection, Docker configuration, and automated emails are structured in your project.

---

## 1. How Your Credentials Were Stored (Security Architecture)

We used **Option 2 (Local `.env` File with Git Protection)**:

1. **Root `.env` File**:
   - Stored in the root folder of your project (`.env`).
   - Contains your credentials:
     ```properties
     MAIL_USERNAME=<YOUR_GMAIL_ADDRESS>
     MAIL_PASSWORD=<YOUR_16_CHAR_APP_PASSWORD>
     ```
   *(Note: The actual values are stored securely inside your local `.env` and are NOT shown in this documentation or committed to any repository).*

2. **Protected by `.gitignore`**:
   - A `.gitignore` file was created in your project root containing:
     ```
     .env
     .env.local
     ```
   - This ensures that whenever you run `git add .` or push to GitHub/GitLab, your `.env` file **will NEVER be committed or leaked online**.

3. **`docker-compose.yml` Automatic Injection**:
   - In `docker-compose.yml`, `notification-service` is configured as:
     ```yaml
     notification-service:
       build: ./notification-service
       container_name: notification-service
       ports:
         - "8085:8085"
       depends_on:
         - eureka-server
       networks:
         - ecommerce-network
       environment:
         - EUREKA_CLIENT_SERVICEURL_DEFAULTZONE=http://eureka-server:8761/eureka/
         - MAIL_USERNAME=${MAIL_USERNAME}
         - MAIL_PASSWORD=${MAIL_PASSWORD}
     ```
   - When you execute `docker compose up -d`, Docker automatically reads the `.env` file from the current directory and injects `MAIL_USERNAME` and `MAIL_PASSWORD` into the container.
   - **You do NOT need to type command line set/export commands every time.**

---

## 2. Summary of Changes Made Across the Project

### A. `notification-service/pom.xml`
- Added `spring-boot-starter-mail` (compatible with Spring Boot 3.3.4 & Java 17).
- Automatically brings in Jakarta Mail 2.x and Spring Mail context support.

### B. `notification-service/src/main/resources/application.yml`
- Configured Gmail SMTP settings using environment variable placeholders:
  ```yaml
  spring:
    mail:
      host: smtp.gmail.com
      port: 587
      username: ${MAIL_USERNAME}
      password: ${MAIL_PASSWORD}
      properties:
        mail:
          smtp:
            auth: true
            starttls:
              enable: true
              required: true
            connectiontimeout: 5000
            timeout: 5000
            writetimeout: 5000
  ```

### C. Created `EmailService.java`
- Located at: `notification-service/src/main/java/com/ecommerce/notificationservice/service/EmailService.java`.
- Implements `JavaMailSender` and `MimeMessageHelper` with UTF-8 HTML templates.
- Includes methods:
  - `sendSellerApprovalEmail(sellerEmail, sellerName, businessName)`
  - `sendSellerRejectionEmail(sellerEmail, sellerName, reason)`
  - `sendProductApprovalEmail(sellerEmail, productName, productId)`
  - `sendProductRejectionEmail(sellerEmail, productName, productId, reason)`
  - `sendOrderConfirmationEmail(customerEmail, orderId, amount, message)`
  - `sendPaymentSuccessEmail(customerEmail, orderId, amount, transactionId)`
  - `sendPaymentFailureEmail(customerEmail, orderId, amount, failureReason)`
  - `sendForgotPasswordEmail(recipientEmail, resetTokenOrLink)`

### D. Automated Triggers in `NotificationController.java`
- Automatically invokes `EmailService`:
  - **Seller Approved**: When admin approves a seller (`POST /api/notify/seller-status` with event `SELLER_APPROVED`).
  - **Seller Rejected**: When admin rejects a seller (`POST /api/notify/seller-status` with event `SELLER_REJECTED`).
  - **Product Approved**: When admin approves a product (`POST /api/notify/product-event` with event `PRODUCT_APPROVED`).
  - **Product Rejected**: When admin rejects a product (`POST /api/notify/product-event` with event `PRODUCT_REJECTED`).
  - **Order Confirmed**: When order completes (`POST /api/notify` with `customerEmail`).
  - **Payment Succeeded / Failed**: Via `POST /api/notify/payment-event`.
  - **Forgot Password**: Via `POST /api/notify/forgot-password`.

---

## 3. How to Run

### Via Docker (Zero Typing Required)
Run from the root directory:
```bash
docker compose up -d --build
```
Docker will read `.env` automatically, build the containers, and run `notification-service` with active Gmail SMTP.

### Checking Email Logs
To view email delivery logs live:
```bash
docker logs -f notification-service
```
You will see:
```
📧 Email sent successfully | To: ... | Subject: '...'
```
