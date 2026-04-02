# Finance Dashboard Backend

A production-ready RESTful backend API built with Spring Boot, serving as the core engine for a Finance Dashboard platform. It provides completely secure, role-based access to financial records and powerful aggregated analytics.

## 🚀 Key Features

* **Advanced Role-Based Access Control (RBAC):** Tiered roles (`ADMIN`, `ANALYST`, `VIEWER`).
* **Ownership Data Isolation:** Users only have access to their own financial records, while Admins have full system oversight.
* **Stateless JWT Security:** High-performance, cryptographically signed token authentication preventing unauthorized or deactivated user access.
* **Smart Dashboard Analytics:** Server-side data aggregation pushing the heavy lifting to the database (Net Balance, Category totals, Monthly Trends).
* **Soft Deletes & Auditing:** Automated `created_at` and `updated_at` tracking, with non-destructive soft deletes for robust data recovery.

## 🛠️ Technology Stack

* **Java 21**
* **Spring Boot 3.5.x**
* **Spring Data JPA & Hibernate**
* **Spring Security & JJWT (0.12.x)**
* **MySQL 8+**
* **Lombok & Validation API**

## ⚙️ Prerequisites

* JDK 21 installed (`java -version`)
* Maven installed (or use the provided `mvnw` wrapper)
* MySQL Server running on `localhost:3306`

## 📦 Setup Instructions

**1. Create the Database**
Open your MySQL terminal and run:
```sql
CREATE DATABASE finance_dashboard;
```

**2. Configure Environment Variables**
Configure the following variables in your environment or directly inside `src/main/resources/application.properties`:

| Variable | Description |
| --- | --- |
| `DB_URL` | `jdbc:mysql://localhost:3306/finance_dashboard` |
| `DB_USERNAME` | Your MySQL username |
| `DB_PASSWORD` | Your MySQL password |
| `JWT_SECRET` | A secure, 64-character random hash |
| `SERVER_PORT` | The port the app runs on (defaults to `8080`) |

**3. Run the Application**
```bash
./mvnw spring-boot:run
```
*(On Windows, use `.\mvnw.cmd spring-boot:run`)*

## 🔐 Admin Setup (First Time)

By default, new registrations are assigned the `VIEWER` role. To safely create your application's first `ADMIN`:

1. Start the server (this auto-seeds the roles into the DB).
2. Hit `POST /api/auth/register` to create your master user account.
3. Hook into your MySQL database and manually assign the admin role:
```sql
USE finance_dashboard;
INSERT INTO user_roles (user_id, role_id) VALUES (1, 1);
```
Once your first Admin is created, all future roles can be managed dynamically via `PUT /api/users/{id}/roles`.

## 📡 API Overview

*For full details, please refer to the provided Postman Collection (`Finance_Dashboard_Postman_Collection.json`) or generating the DOCX documentation.*

### Authentication & Access
* `POST /api/auth/register` - Create an account
* `POST /api/auth/login` - Authenticate and receive a JWT

### Financial Records (Transactions)
* `POST /api/transactions` - Securely log a new Income/Expense
* `GET /api/transactions` - Fetch records (with Pagination, Types & Category filters)
* `DELETE /api/transactions/{id}` - Safe soft-delete (Admin Only)

### Dashboard Analytics
* `GET /api/dashboard/summary` - Key metrics (Income vs Expense vs Net)
* `GET /api/dashboard/category-totals` - Expenditures broken down by category
* `GET /api/dashboard/monthly-trends` - Month-over-month performance data

## 📄 License
This platform was built as part of a Spring Boot backend assessment demonstrating foundational architecture, data modeling, and security design.
