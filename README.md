# Backend Developer Assignment — Secure RESTful API for Resource Booking

A complete, production-ready RESTful Resource Booking System built with **Java 17**, **Spring Boot 3.3**, **Spring Security 6**, **JWT Authentication**, **BCrypt Password Hashing**, **Role-Based Access Control (RBAC)**, **JPA/Hibernate**, and **MySQL Database Integration**.

---

## 1. Description

The Resource Booking System provides a secure, robust RESTful API for booking high-value corporate resources (such as conference rooms, vehicles, projectors, laptops, and meeting rooms).

Key architectural features include:
- **Stateless JWT Authentication**: Secure login and token-based API request authorization.
- **Strict Reservation Ownership**: User identity is derived strictly from the authenticated JWT token context; client-submitted user IDs are explicitly rejected to prevent privilege escalation.
- **Role-Based Access Control (RBAC)**: Distinguishes `ADMIN` and `USER` authorities.
- **Dynamic Filtering, Pagination & Sorting**: High-performance querying using Spring Data `JpaSpecificationExecutor`, `Pageable`, and `Sort`.
- **Validation & Global Exception Handling**: Centralized exception handling with structured JSON error bodies.
- **OpenAPI / Swagger UI**: Built-in interactive API documentation with Bearer Token support.

---

## 2. Technologies

- **Java**: 17
- **Framework**: Spring Boot 3.3.3
- **Security**: Spring Security 6.x, BCrypt, JJWT (0.12.6)
- **Data Persistence**: Spring Data JPA, Hibernate ORM
- **Database**: MySQL 8.x (Production/Local), H2 In-Memory (Automated Testing)
- **Build Tool**: Maven 3.x
- **Validation**: Jakarta Bean Validation (`jakarta.validation`)
- **Documentation**: SpringDoc OpenAPI UI 2.6.0
- **Testing**: JUnit 5, Mockito, MockMvc, Spring Boot Test

---

## 3. Key Features

- **Public Authentication**: `/auth/login` endpoint issuing signed HMAC-SHA256 JWT tokens.
- **Resource Management**:
  - `USER` and `ADMIN` can view resources.
  - `ADMIN` only can create, update, and delete resources.
- **Reservation Lifecycle & Ownership**:
  - `USER` can create reservations, view their own reservations, update their own reservations, and cancel/delete their own reservations.
  - `USER` attempts to view, edit, or delete another user's reservation return `403 Forbidden`.
  - `ADMIN` can view and manage all reservations across the system.
- **Advanced Querying**:
  - Filter reservations by `status` (`PENDING`, `CONFIRMED`, `CANCELLED`).
  - Filter reservations by `minPrice` and `maxPrice`.
  - Combine filters seamlessly while preserving user ownership scoping.
  - Paginate results using `page` and `size` parameters.
  - Sort by any field (e.g. `price`, `startTime`, `createdAt`) in `asc` or `desc` order.
- **Data Guardrails**:
  - Start time must be strictly before end time (`startTime < endTime`).
  - Price must be greater than zero (`price > 0`, `BigDecimal`).
  - Automated booking overlap prevention for active reservations.

---

## 4. Requirements

- **Java Development Kit (JDK)**: 17 or higher
- **Maven**: 3.8+ (or Maven Wrapper)
- **Database**: MySQL 8.0+
- **Git**
- **IDE**: IntelliJ IDEA / Eclipse / VS Code

---

## 5. Database Setup

1. Log into your MySQL server:
```sql
mysql -u root -p
```

2. Create the target database:
```sql
CREATE DATABASE resource_booking_db;
```

---

## 6. Environment Variables

The application is configured using standard environment variables (with fallback defaults for local development):

| Environment Variable | Description | Default Value |
| -------------------- | ----------- | ------------- |
| `DB_URL` | MySQL JDBC Connection URL | `jdbc:mysql://localhost:3306/resource_booking_db` |
| `DB_USERNAME` | Database username | `root` |
| `DB_PASSWORD` | Database password | `root` |
| `JWT_SECRET` | Base64 or string secret key (min 256 bits) | `404E635266556...` |
| `JWT_EXPIRATION` | Token expiration in milliseconds | `86400000` (24h) |

Copy `.env.example` to create your custom environment configuration:
```bash
cp .env.example .env
```

---

## 7. How to Run

### Command Line
```bash
# Compile and run unit/integration tests
mvn clean test

# Run the Spring Boot Application
mvn spring-boot:run
```

### IntelliJ IDEA
1. Open IntelliJ IDEA -> `File` -> `Open` -> Select project directory.
2. Ensure Project SDK is set to Java 17+.
3. Run `ResourceBookingApplication.java` (located at `src/main/java/com/example/resourcebooking/ResourceBookingApplication.java`).

---

## 8. Seed Users & Data

On application startup, `DataInitializer` idempotently seeds sample users and resources for testing:

| Username | Password | Role | Description |
| -------- | -------- | ---- | ----------- |
| `admin` | `Admin@123` | `ADMIN` | Administrator with full privileges |
| `user` | `User@123` | `USER` | Standard booker with ownership limits |

> [!NOTE]
> Passwords in the database are hashed with BCrypt. Plain-text passwords are never stored.

---

## 9. API Endpoints Summary

| Method | Endpoint | Allowed Roles | Description |
| ------ | -------- | ------------- | ----------- |
| `POST` | `/auth/login` | Public | Authenticate user and receive JWT token |
| `GET` | `/resources` | `USER`, `ADMIN` | List all resources |
| `GET` | `/resources/{id}` | `USER`, `ADMIN` | Get resource by ID |
| `POST` | `/resources` | `ADMIN` | Create a new resource |
| `PUT` | `/resources/{id}` | `ADMIN` | Update a resource |
| `DELETE` | `/resources/{id}` | `ADMIN` | Delete a resource |
| `POST` | `/reservations` | `USER`, `ADMIN` | Create reservation (user from JWT) |
| `GET` | `/reservations` | `USER`, `ADMIN` | List reservations (USER sees own; ADMIN sees all) |
| `GET` | `/reservations/{id}` | `USER`, `ADMIN` | Get reservation by ID (Ownership enforced) |
| `PUT` | `/reservations/{id}` | `USER`, `ADMIN` | Update reservation (Ownership enforced) |
| `DELETE` | `/reservations/{id}` | `USER`, `ADMIN` | Delete reservation (Ownership enforced) |

---

## 10. Swagger / OpenAPI Documentation

Swagger UI is automatically available when running the application:

- **Swagger UI URL**: `http://localhost:8080/swagger-ui.html`
- **OpenAPI JSON Spec**: `http://localhost:8080/v3/api-docs`

To authenticate in Swagger UI:
1. Call `POST /auth/login` with seed credentials.
2. Copy the `token` string from response.
3. Click **Authorize** (top right) in Swagger UI.
4. Enter token into the `bearerAuth` field and click **Authorize**.

---

## 11. Authentication & Ownership Architecture

```text
HTTP Request
    │
    ▼
JwtAuthenticationFilter ──► Extracts "Bearer <token>" ──► Validates Signature & Expiration
    │
    ▼
CustomUserDetailsService ──► Loads User Details & Roles into SecurityContext
    │
    ▼
Spring Security RBAC ──► Checks URL permissions (ADMIN vs USER)
    │
    ▼
ReservationService ──► Resolves Authenticated User from SecurityContext
                        └─► Rejects client-provided user IDs
                        └─► Enforces Ownership for GET / PUT / DELETE /{id}
```

---

## 12. Example Requests (cURL)

### 1. User Login
```bash
curl -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "user",
    "password": "User@123"
  }'
```

### 2. Create Reservation (as USER)
```bash
curl -X POST http://localhost:8080/reservations \
  -H "Authorization: Bearer <YOUR_JWT_TOKEN>" \
  -H "Content-Type: application/json" \
  -d '{
    "resourceId": 1,
    "price": 1500.50,
    "status": "PENDING",
    "startTime": "2026-09-10T10:00:00",
    "endTime": "2026-09-10T12:00:00"
  }'
```

### 3. Filter, Paginate, and Sort Reservations
```bash
curl -X GET "http://localhost:8080/reservations?status=CONFIRMED&minPrice=100&maxPrice=2000&page=0&size=5&sort=price,desc" \
  -H "Authorization: Bearer <YOUR_JWT_TOKEN>"
```

---

## 13. Standard Error Responses

Errors return standardized JSON payloads:

```json
{
  "timestamp": "2026-08-31T16:30:00.000",
  "status": 403,
  "error": "Forbidden",
  "message": "Access denied: You do not own this reservation",
  "path": "/reservations/42"
}
```

Validation failure example (400 Bad Request):
```json
{
  "timestamp": "2026-08-31T16:30:00.000",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "path": "/reservations",
  "errors": {
    "price": "Price must be greater than 0"
  }
}
```

---

## 14. Testing Guide

Run the full automated test suite using Maven:
```bash
mvn clean test
```

Tests cover:
- **Authentication**: Successful login, invalid password (401), JWT generation.
- **Authorization**: USER forbidden from creating/modifying resources (403), ADMIN allowed.
- **Reservation Ownership**: USER accessing own reservation (200 OK), USER accessing another user's reservation (403 Forbidden), ADMIN accessing any reservation (200 OK).
- **Validation**: Negative prices, invalid date ranges (`startTime >= endTime`), missing fields.
- **Filtering, Pagination, and Sorting**: Specification filtering and sorting logic.

---

## 15. Requirement Acceptance Checklist

- [x] **Secure JWT Authentication**: Implemented via `JwtService`, `JwtAuthenticationFilter`, and `SecurityConfig`.
- [x] **BCrypt Password Hashing**: Passwords stored using `BCryptPasswordEncoder`.
- [x] **Role-Based Access Control**: `ADMIN` and `USER` roles enforced at URL and method levels.
- [x] **Resource CRUD**: Complete create, read, update, delete endpoints for bookable resources.
- [x] **Reservation CRUD & Ownership**: Strict ownership enforcement derived from authenticated JWT. Request body does NOT accept `userId`.
- [x] **Reservation Status**: `PENDING`, `CONFIRMED`, `CANCELLED` enums supported.
- [x] **Monetary Precision**: Prices represented as `BigDecimal` with `@DecimalMin("0.01")` validation.
- [x] **Date/Time Validation**: Enforces `startTime < endTime` with 400 Bad Request on violation.
- [x] **Filtering, Pagination & Sorting**: `JpaSpecificationExecutor` dynamic filters (`status`, `minPrice`, `maxPrice`) with `Pageable` and `Sort`.
- [x] **Global Exception Handling**: `@RestControllerAdvice` handling custom and Spring MVC exceptions cleanly.
- [x] **Database Integration**: Spring Data JPA with MySQL production driver and in-memory H2 test profile.
- [x] **OpenAPI / Swagger**: Full OpenAPI 3 documentation with Bearer JWT UI authorization.
- [x] **Automated Tests**: Unit and MockMvc integration test suite passing cleanly.
