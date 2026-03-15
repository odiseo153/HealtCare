# Healthcare Management API

REST API for managing healthcare appointments, built with Spring Boot 4.0 following Hexagonal Architecture (Ports & Adapters).

## Features

- JWT authentication via HttpOnly cookie
- Full CRUD for Doctors, Patients, Users and Appointments
- Soft delete for Doctors and Patients
- Appointment business rules (status transitions, conflict detection, inactive patient check)
- Paginated responses with default sort by newest
- Flyway database migrations
- Swagger UI documentation
- Global exception handler with detailed error responses

## Tech Stack

| Layer | Technology |
|---|---|
| Language | Java 21 |
| Framework | Spring Boot 4.0.3 |
| Security | Spring Security + JWT (jjwt 0.12.x) |
| Persistence | Spring Data JPA + Hibernate 7 |
| Database | MySQL 8 |
| Migrations | Flyway |
| Validation | Jakarta Bean Validation |
| Documentation | SpringDoc OpenAPI 3 (Swagger UI) |
| Utilities | Lombok, JavaFaker |

## Architecture

The project uses **Hexagonal Architecture** (Ports & Adapters), organized into 5 modules: `auth`, `user`, `doctor`, `patient`, `appointment`.

Each module follows the same internal structure:

```
module/
├── adapters/
│   ├── controllers/       # HTTP adapters (REST controllers)
│   └── repositories/      # Persistence adapters (JPA entities, repositories)
├── domain/
│   ├── contracts/         # Ports (interfaces)
│   ├── entities/          # Domain entities (pure Java)
│   └── services/          # Business logic (one class per use case)
└── http/
    ├── requests/          # Input DTOs (@Valid)
    └── resources/         # Output DTOs (response mappers)
```

Shared infrastructure lives in `shared/` (security config, JWT, global exception handler, audit).

## Getting Started

### Prerequisites

- Java 21+
- Maven 3.9+
- MySQL 8+

### 1. Clone the repository

```bash
git clone <repository-url>
cd app
```

### 2. Create the database

```sql
CREATE DATABASE healthcare;
```

> Flyway will handle all table creation automatically on first startup.

### 3. Configure the application

Edit `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/healthcare
spring.datasource.username=root
spring.datasource.password=your_password
```

JWT configuration via environment variables (optional, defaults work for development):

```bash
export JWT_SECRET=your-base64-encoded-secret-key-min-32-bytes
export JWT_EXPIRATION=86400000   # 24 hours in milliseconds
```

### 4. Run the application

```bash
mvn spring-boot:run
```

The API will be available at `http://localhost:8080`.

Swagger UI: `http://localhost:8080/swagger-ui.html`

### 5. Create the first admin user

Use the password hash utility before creating users:

```http
GET /api/v1/users/hash?password=yourpassword
```

Then create the user:

```http
POST /api/v1/users
Content-Type: application/json

{
  "email": "admin@hospital.com",
  "password": "$2a$10$...",
  "role": "ADMIN"
}
```

## Authentication

All endpoints except `/api/v1/auth/**` require a valid JWT token.

**Login:**

```http
POST /api/v1/auth/login
Content-Type: application/json

{
  "email": "admin@hospital.com",
  "password": "yourpassword"
}
```

The token is returned in the response body **and** set as an HttpOnly cookie (`jwt`) that is sent automatically on every subsequent request.

**Logout:**

```http
POST /api/v1/auth/logout
```

Clears the JWT cookie.

## API Reference

### Auth

| Method | Endpoint | Auth | Description |
|--------|----------|------|-------------|
| POST | `/api/v1/auth/login` | No | Login |
| POST | `/api/v1/auth/logout` | Yes | Logout |

### Users

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/v1/users` | List users (paginated) |
| GET | `/api/v1/users/{id}` | Get user by ID |
| POST | `/api/v1/users` | Create user |
| PUT | `/api/v1/users/{id}` | Update user |
| DELETE | `/api/v1/users/{id}` | Delete user |
| GET | `/api/v1/users/hash?password=` | Utility: hash a plain password |

**Roles:** `ADMIN`, `DOCTOR`, `RECEPTIONIST`

### Doctors

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/v1/doctors` | List doctors (paginated) |
| GET | `/api/v1/doctors/{id}` | Get doctor by ID |
| POST | `/api/v1/doctors` | Create doctor |
| PUT | `/api/v1/doctors/{id}` | Update doctor |
| DELETE | `/api/v1/doctors/{id}` | Soft delete doctor |

**Note:** `licenseNumber` is immutable after creation. Soft-deleted doctors are automatically excluded from all queries.

### Patients

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/v1/patients` | List patients (paginated) |
| GET | `/api/v1/patients/{id}` | Get patient by ID |
| POST | `/api/v1/patients` | Create patient |
| PUT | `/api/v1/patients/{id}` | Update patient |
| DELETE | `/api/v1/patients/{id}` | Soft delete patient |

**Blood types:** `A+`, `A-`, `B+`, `B-`, `AB+`, `AB-`, `O+`, `O-`

### Appointments

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/v1/appointments` | List appointments (paginated) |
| GET | `/api/v1/appointments/{id}` | Get appointment by ID |
| POST | `/api/v1/appointments` | Create appointment |
| PUT | `/api/v1/appointments/{id}` | Update appointment |
| DELETE | `/api/v1/appointments/{id}` | Delete appointment |

**Statuses:** `SCHEDULED` → `CONFIRMED` → `COMPLETED` / `CANCELLED` / `NO_SHOW`

## Pagination

All list endpoints support pagination via query parameters:

```http
GET /api/v1/doctors?page=0&size=10&sort=id,desc
```

| Parameter | Default | Description |
|-----------|---------|-------------|
| `page` | `0` | Page number (0-indexed) |
| `size` | `10` | Records per page |
| `sort` | `id,desc` | Sort field and direction |

## Business Rules

| Rule | Description |
|------|-------------|
| No double-booking | A doctor cannot have two appointments at the same time |
| Inactive patient | An inactive patient cannot schedule new appointments |
| CONFIRMED only from SCHEDULED | An appointment can only be confirmed if currently SCHEDULED |
| COMPLETED only from CONFIRMED | An appointment can only be completed if currently CONFIRMED |
| Notes on completion only | Clinical notes can only be added when completing an appointment |

## Database Schema

```
users
├── id, email, password, role (ADMIN/DOCTOR/RECEPTIONIST), enabled

doctors
├── id, first_name, last_name, email, phone, specialty, license_number, available
├── created_at, updated_at, created_by, deleted_at (soft delete)

patients
├── id, first_name, last_name, email, phone, date_of_birth, blood_type, address, active
├── created_at, updated_at, created_by (soft delete via active flag)

appointments
├── id, patient_id (FK), doctor_id (FK), scheduled_at, status, reason, notes
├── created_at, updated_at, created_by
```

Migrations are managed by Flyway in `src/main/resources/db/migration/`.

## Error Responses

All errors follow a consistent format:

```json
{
  "status": 422,
  "error": "Unprocessable Entity",
  "message": "Doctor already has an appointment at that time",
  "errors": null,
  "path": "/api/v1/appointments",
  "exceptionType": "BusinessRuleException",
  "timestamp": "2026-03-15T10:30:00"
}
```

| Status | When |
|--------|------|
| 400 | Validation errors, malformed JSON |
| 401 | Missing or invalid JWT token |
| 403 | Authenticated but insufficient permissions |
| 404 | Resource not found |
| 422 | Business rule violation |
| 500 | Unexpected server error |

## Project Structure

```
src/
├── main/
│   ├── java/com/healthcare/
│   │   ├── appointment/
│   │   ├── auth/
│   │   ├── doctor/
│   │   ├── patient/
│   │   ├── shared/          # Security, JWT, exception handling
│   │   └── user/
│   └── resources/
│       ├── db/migration/    # Flyway SQL migrations
│       └── application.properties
└── test/
```
