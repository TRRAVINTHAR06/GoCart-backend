# GoCart Backend - Smart Self-Checkout System

## 🛒 Overview
GoCart is an enterprise-level smart self-checkout backend built with Spring Boot + PostgreSQL + JWT.

---

## 🚀 Tech Stack
- **Java 17**
- **Spring Boot 3.2.0**
- **Spring Security + JWT**
- **Spring Data JPA**
- **PostgreSQL**
- **Lombok**
- **Maven**

---

## ⚙️ Setup Instructions

### 1. PostgreSQL Setup
```sql
CREATE DATABASE gocart_db;
```

### 2. Configure `application.properties`
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/gocart_db
spring.datasource.username=postgres
spring.datasource.password=your_password
jwt.secret=GoCartSuperSecretKeyForJWTTokenGenerationAndValidation2024GoCartApp
```

### 3. Build & Run
```bash
mvn clean install
mvn spring-boot:run
```

Server starts at: `http://localhost:8080`

---

## 🔐 Default Admin Credentials
On first run, a default admin is automatically created:
- **Email:** `admin@gocart.com`
- **Password:** `admin@123`

---

## 📁 Project Structure
```
com.gocart
├── controller      → REST API endpoints
├── service         → Business logic
├── repository      → JPA database access
├── model           → JPA entities
├── dto             → Request/Response objects
├── security        → JWT, filters, UserDetails
├── config          → SecurityConfig, CorsConfig, DataSeeder
└── exception       → Global exception handling
```

---

## 🗃️ Database Tables
| Table        | Description                        |
|--------------|------------------------------------|
| users        | All users (ADMIN, EMPLOYEE, CUSTOMER) |
| products     | Product catalog with barcode       |
| carts        | Active shopping carts              |
| cart_items   | Items in each cart                 |
| bills        | Generated bills with weight info   |
| bill_items   | Individual bill line items         |
| payments     | Payment records                    |

---

## 🌐 API Reference

### Auth APIs
| Method | Endpoint            | Description        | Auth |
|--------|---------------------|--------------------|------|
| POST   | /api/auth/register  | Register customer  | No   |
| POST   | /api/auth/login     | Login              | No   |

### Product APIs
| Method | Endpoint                         | Description              | Role           |
|--------|----------------------------------|--------------------------|----------------|
| GET    | /api/products                    | Get all products         | Public         |
| GET    | /api/products/{id}               | Get product by ID        | Public         |
| GET    | /api/products/barcode/{barcode}  | Scan barcode             | Public         |
| POST   | /api/products                    | Create product           | ADMIN/EMPLOYEE |
| PUT    | /api/products/{id}               | Update product           | ADMIN/EMPLOYEE |
| DELETE | /api/products/{id}               | Delete product           | ADMIN/EMPLOYEE |
| GET    | /api/products/low-stock          | Get low stock items      | ADMIN/EMPLOYEE |

### Cart APIs
| Method | Endpoint          | Description        | Auth        |
|--------|-------------------|--------------------|-------------|
| GET    | /api/cart         | Get cart           | Any         |
| POST   | /api/cart/add     | Add item to cart   | Any         |
| DELETE | /api/cart/remove  | Remove item        | Any         |
| POST   | /api/cart/checkout| Checkout & gen bill| Any         |

### Billing & Payment APIs
| Method | Endpoint          | Description        | Auth        |
|--------|-------------------|--------------------|-------------|
| POST   | /api/cart/checkout| Generate bill      | Any         |
| GET    | /api/bills/{id}   | Get bill           | Authenticated |
| POST   | /api/payment      | Process payment    | Any         |

### Admin APIs (ADMIN only)
| Method | Endpoint                     | Description           |
|--------|------------------------------|-----------------------|
| GET    | /api/admin/users             | Get all users         |
| POST   | /api/admin/employees         | Create employee       |
| PUT    | /api/admin/users/{id}/toggle | Enable/disable user   |
| GET    | /api/admin/analytics         | Dashboard analytics   |

---

## 🔒 JWT Authentication

All protected routes require:
```
Authorization: Bearer <your_token>
```

---

## ⚖️ Weight Verification System

Each product has a `weight` field (in grams per unit).

At checkout:
- System calculates `expectedWeight` = sum of (product.weight × quantity)
- Frontend sends `actualWeight` from exit counter scale
- If deviation > 5%, bill is marked `WEIGHT_MISMATCH` and payment is blocked

---

## 💡 Guest Checkout

Guest users don't need to register. They use a `sessionId`:
```json
{
  "barcode": "1234567890",
  "quantity": 2,
  "sessionId": "guest-abc-123"
}
```

---

## 🛠️ Roles
| Role     | Permissions                                      |
|----------|--------------------------------------------------|
| ADMIN    | Full access: users, products, analytics, billing |
| EMPLOYEE | Product management, stock management             |
| CUSTOMER | Cart, checkout, payment, view own bills          |
| GUEST    | Cart, checkout, payment (session-based)          |

---

## 📦 Sample Requests

### Register
```json
POST /api/auth/register
{
  "name": "Arjun Kumar",
  "email": "arjun@example.com",
  "password": "pass@123",
  "phone": "9876543210"
}
```

### Add to Cart (Customer)
```json
POST /api/cart/add
Authorization: Bearer <token>
{
  "barcode": "8901234567890",
  "quantity": 2
}
```

### Add to Cart (Guest)
```json
POST /api/cart/add
{
  "barcode": "8901234567890",
  "quantity": 2,
  "sessionId": "guest-session-xyz"
}
```

### Checkout
```json
POST /api/cart/checkout
{
  "sessionId": "guest-session-xyz",
  "actualWeight": 450.0
}
```

### Payment
```json
POST /api/payment
{
  "billId": 1,
  "paymentMethod": "UPI"
}
```
