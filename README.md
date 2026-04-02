# Finance Dashboard Backend

A production-ready RESTful backend API built with Spring Boot, serving as the core engine for a Finance Dashboard platform. It provides completely secure, role-based access to financial records and powerful aggregated analytics.

## 🚀 Key Features

* **Advanced Role-Based Access Control (RBAC):** Tiered roles (`ADMIN`, `ANALYST`, `VIEWER`).
* **Ownership Data Isolation:** Users only have access to their own financial records, while Admins have full system oversight.
* **Stateless JWT Security:** High-performance, cryptographically signed token authentication.
* **Smart Dashboard Analytics:** Server-side data aggregation pushing the heavy lifting to the database.
* **Soft Deletes & Auditing:** Automated `created_at` and `updated_at` tracking, with non-destructive soft deletes.

## 🛠️ Technology Stack

* **Java 21**, **Spring Boot 3.5.x**
* **Spring Data JPA**, **MySQL 8+**
* **Spring Security**, **JJWT (0.12.x)**

## 📦 Setup Instructions

1. **Create the Database:** `CREATE DATABASE finance_dashboard;`
2. **Configure Environment Variables (or `application.properties`):** Add `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET`.
3. **Run the Application:** 
```bash
./mvnw spring-boot:run
```

---

## 📡 Complete API Documentation

### Standard Response Envelope
All API endpoints follow this standard JSON format for both success and error responses:
```json
{
  "success": true,
  "message": "Detailed message context",
  "data": { ... }
}
```

> **Note:** All endpoints under Financial Records, Dashboard, and User Management require the `Authorization` header:
> `Authorization: Bearer <your_jwt_token>`

---

### 1. Authentication

#### `POST /api/auth/register`
Registers a new user (receives `VIEWER` role by default).
* **Body:**
```json
{
  "username": "johndoe",
  "email": "john@example.com",
  "password": "securePASS123",
  "fullName": "John Doe"
}
```

#### `POST /api/auth/login`
Authenticates a user and returns a JWT token.
* **Body:**
```json
{
  "username": "johndoe",
  "password": "securePASS123"
}
```

---

### 2. Financial Records (Transactions)

#### `POST /api/transactions`
Creates a new financial record. **(Requires ADMIN role)**
* **Body:**
```json
{
  "amount": 5000.00,
  "type": "INCOME",
  "category": "Salary",
  "date": "2024-03-01",
  "description": "March Salary"
}
```

#### `GET /api/transactions`
Retrieves a paginated list of transactions. Non-admins only see their own records.
* **Query Params:** `?type=INCOME&category=Salary&page=0&size=10&sort=date,desc`

#### `GET /api/transactions/{id}`
Retrieves a single transaction by its ID.

#### `PUT /api/transactions/{id}`
Updates an existing transaction. **(Requires ADMIN role)**

#### `DELETE /api/transactions/{id}`
Soft deletes a transaction. **(Requires ADMIN role)**

---

### 3. Dashboard Analytics

#### `GET /api/dashboard/summary`
Gets total income, total expenses, and net balance.

#### `GET /api/dashboard/category-totals`
Gets total spending/income grouped by category.

#### `GET /api/dashboard/monthly-trends`
Gets performance (income vs expenses vs net) grouped by month.

#### `GET /api/dashboard/recent-transactions?count=10`
Gets the `N` most recent transactions for the user.

---

### 4. User Management (Requires ADMIN Role)

#### `GET /api/users`
Retrieves a paginated list of all registered users in the system.

#### `PUT /api/users/{id}/roles`
Promotes or demotes a user's roles.
* **Body:**
```json
{
  "roles": ["ADMIN", "ANALYST"]
}
```

#### `PUT /api/users/{id}/status`
Activates or deactivates a user (blocks login and nullifies active tokens).
* **Body:**
```json
{
  "status": "INACTIVE"
}
```
