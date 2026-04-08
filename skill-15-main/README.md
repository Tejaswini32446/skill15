# Corporate Portal – JWT-Based Authentication & Role Authorization

A Spring Boot application demonstrating **JWT authentication** and **Role-Based Access Control (RBAC)** for a corporate portal.

---

## 📋 Table of Contents
- [Tech Stack](#tech-stack)
- [Project Structure](#project-structure)
- [How It Works](#how-it-works)
- [Setup & Run](#setup--run)
- [API Endpoints](#api-endpoints)
- [Postman Testing Guide](#postman-testing-guide)
- [Test Cases](#test-cases)

---

## 🛠 Tech Stack

| Technology | Purpose |
|---|---|
| Spring Boot 3.2 | Application framework |
| Spring Security 6 | Authentication & Authorization |
| JJWT 0.11.5 | JWT token generation & validation |
| Spring Data JPA | Database access layer |
| H2 (In-Memory) | Embedded database |
| Lombok | Boilerplate reduction |
| JUnit 5 + MockMvc | Integration testing |

---

## 📁 Project Structure

```
src/main/java/com/corporate/portal/
│
├── CorporatePortalApplication.java       # Entry point + user seeding
│
├── entity/
│   ├── Role.java                         # Enum: ADMIN, EMPLOYEE
│   ├── User.java                         # Task 1: User entity (username, password, role)
│   └── Employee.java                     # Employee record entity
│
├── repository/
│   ├── UserRepository.java               # JPA repo for User
│   └── EmployeeRepository.java           # JPA repo for Employee
│
├── security/
│   ├── JwtUtil.java                      # Task 2: JWT generation & validation
│   └── CustomUserDetailsService.java     # Loads user from DB for Spring Security
│
├── filter/
│   └── JwtAuthenticationFilter.java      # Task 3: JWT filter (OncePerRequestFilter)
│
├── config/
│   ├── SecurityConfig.java               # Task 3: Security config & route protection
│   ├── Dtos.java                         # Request/Response DTOs
│   └── GlobalExceptionHandler.java       # 401/403 JSON error responses
│
└── controller/
    ├── AuthController.java               # Task 2: POST /login
    ├── AdminController.java              # Task 4a/4b: /admin/add, /admin/delete
    └── EmployeeController.java           # Task 4c: /employee/profile
```

---

## 🔐 How It Works

### JWT Authentication Flow

```
Client                          Server
  │                               │
  │─── POST /login ──────────────►│
  │    {username, password}        │ 1. AuthenticationManager authenticates
  │                               │ 2. BCrypt verifies password
  │◄── 200 OK + JWT Token ────────│ 3. JwtUtil generates signed token
  │                               │
  │─── GET /employee/profile ────►│
  │    Authorization: Bearer JWT  │ 4. JwtAuthenticationFilter intercepts
  │                               │ 5. Extracts & validates token
  │                               │ 6. Sets SecurityContext
  │◄── 200 OK + Profile Data ─────│ 7. Controller responds
```

### Role-Based Access Control

```
/login              → Public (no token needed)
/admin/add          → ADMIN only
/admin/delete/{id}  → ADMIN only
/admin/employees    → ADMIN only
/employee/profile   → EMPLOYEE or ADMIN
/employee/my-tasks  → EMPLOYEE or ADMIN
```

---

## 🚀 Setup & Run

### Prerequisites
- Java 17+
- Maven 3.8+

### Run the Application

```bash
# Clone the repository
git clone https://github.com/<your-username>/corporate-portal-jwt.git
cd corporate-portal-jwt

# Build and run
mvn spring-boot:run
```

The application starts on **http://localhost:8080**

### Default Seeded Users

| Username | Password | Role |
|---|---|---|
| `admin` | `admin123` | ADMIN |
| `john` | `john123` | EMPLOYEE |

### H2 Database Console
- URL: http://localhost:8080/h2-console
- JDBC URL: `jdbc:h2:mem:corporatedb`
- Username: `sa` | Password: *(empty)*

---

## 📡 API Endpoints

### 1. POST /login (Public)

**Request:**
```http
POST http://localhost:8080/login
Content-Type: application/json

{
  "username": "admin",
  "password": "admin123"
}
```

**Success Response (200):**
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "username": "admin",
  "role": "ROLE_ADMIN",
  "tokenType": "Bearer",
  "expiresInSeconds": 86400
}
```

**Failure Response (401):**
```json
{
  "status": "error",
  "message": "Invalid username or password"
}
```

---

### 2. POST /admin/add (ADMIN only)

**Request:**
```http
POST http://localhost:8080/admin/add
Authorization: Bearer <ADMIN_TOKEN>
Content-Type: application/json

{
  "name": "Alice Smith",
  "department": "Engineering",
  "designation": "Software Engineer",
  "email": "alice@company.com"
}
```

**Success Response (201):**
```json
{
  "status": "success",
  "message": "Employee added successfully",
  "data": {
    "id": 1,
    "name": "Alice Smith",
    "department": "Engineering",
    "designation": "Software Engineer",
    "email": "alice@company.com"
  }
}
```

**No Token (403):**
```json
{
  "status": 403,
  "error": "Forbidden",
  "message": "You do not have permission to access this resource."
}
```

---

### 3. DELETE /admin/delete/{id} (ADMIN only)

**Request:**
```http
DELETE http://localhost:8080/admin/delete/1
Authorization: Bearer <ADMIN_TOKEN>
```

**Success Response (200):**
```json
{
  "status": "success",
  "message": "Employee ID 1 deleted successfully",
  "data": null
}
```

**Not Found (404):**
```json
{
  "status": "error",
  "message": "Employee with ID 99 not found"
}
```

---

### 4. GET /employee/profile (EMPLOYEE or ADMIN)

**Request:**
```http
GET http://localhost:8080/employee/profile
Authorization: Bearer <EMPLOYEE_OR_ADMIN_TOKEN>
```

**Success Response (200):**
```json
{
  "status": "success",
  "message": "Profile fetched for: john",
  "data": {
    "username": "john",
    "role": "ROLE_EMPLOYEE",
    "message": "Welcome, john! Here is your profile.",
    "department": "Engineering",
    "status": "Active",
    "email": "john@company.com"
  }
}
```

---

## 🧪 Postman Testing Guide

### Step 1: Import Collection or Test Manually

#### Step 1 – Login as ADMIN
```
Method:  POST
URL:     http://localhost:8080/login
Body (JSON):
{
  "username": "admin",
  "password": "admin123"
}
```
➡ Copy the `token` from the response.

#### Step 2 – Set Authorization Header
In Postman, go to the **Headers** tab of any secured request:
```
Key:   Authorization
Value: Bearer eyJhbGciOiJIUzI1NiJ9...
```

#### Step 3 – Test All Scenarios

| # | Method | URL | Token | Expected |
|---|--------|-----|-------|----------|
| 1 | POST | /login | None | 200 + token |
| 2 | POST | /login (wrong pass) | None | 401 |
| 3 | POST | /admin/add | ADMIN | 201 |
| 4 | POST | /admin/add | EMPLOYEE | 403 |
| 5 | POST | /admin/add | None | 403 |
| 6 | DELETE | /admin/delete/1 | ADMIN | 200 |
| 7 | DELETE | /admin/delete/1 | EMPLOYEE | 403 |
| 8 | GET | /employee/profile | EMPLOYEE | 200 |
| 9 | GET | /employee/profile | ADMIN | 200 |
| 10 | GET | /employee/profile | None | 403 |
| 11 | GET | /employee/profile | Invalid token | 403 |

---

## ✅ Test Cases (JUnit)

Run tests:
```bash
mvn test
```

| Test | Description | Expected |
|---|---|---|
| loginAdmin_validCredentials | Login with admin/admin123 | 200 + JWT |
| loginEmployee_validCredentials | Login with john/john123 | 200 + JWT |
| login_wrongPassword | Login with bad password | 401 |
| adminAdd_withAdminToken | Add employee as ADMIN | 201 |
| adminAdd_withoutToken | Add employee, no token | 403 |
| adminAdd_withEmployeeToken | Add employee as EMPLOYEE | 403 |
| adminDelete_withAdminToken | Delete employee as ADMIN | 200 |
| adminDelete_withoutToken | Delete employee, no token | 403 |
| employeeProfile_withEmployeeToken | Profile as EMPLOYEE | 200 |
| employeeProfile_withAdminToken | Profile as ADMIN | 200 |
| employeeProfile_withoutToken | Profile, no token | 403 |
| employeeProfile_withInvalidToken | Profile, fake token | 403 |
| jwtUtil_generateToken | Token is valid and parseable | Pass |
| jwtUtil_tamperedToken | Tampered token fails | Pass |

---

## 🔑 Key Security Concepts

### JWT Structure
```
Header.Payload.Signature
eyJhbGci...  .  eyJzdWIi...  .  HmacSHA256_Signature
```

### Token Claims
```json
{
  "sub": "admin",
  "role": "ROLE_ADMIN",
  "iat": 1700000000,
  "exp": 1700086400
}
```

### Filter Chain Order
```
Request → JwtAuthenticationFilter → SecurityConfig Rules → Controller
```

---

## 📌 GitHub Push Instructions

```bash
git init
git add .
git commit -m "feat: JWT-based authentication and RBAC implementation"
git remote add origin https://github.com/<your-username>/corporate-portal-jwt.git
git branch -M main
git push -u origin main
```
