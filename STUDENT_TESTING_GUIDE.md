# Student Management API – Testing Lab

This project is a classroom Spring Boot application demonstrating REST CRUD, validation, JWT authentication/authorization, JUnit 5, Mockito, MockMvc, H2 integration testing and JaCoCo coverage.

## Requirements

- JDK 21
- MySQL 8 (for running the application normally)
- Maven Wrapper (included)
- Postman (optional, for manual API exercises)

## 1. Run automated tests (no MySQL required)

The test profile uses an in-memory H2 database. From the project root:

**Windows**
```bat
mvnw.cmd clean test
```

**macOS/Linux**
```bash
./mvnw clean test
```

Run only unit tests:
```bash
mvnw.cmd -Dtest=StudentServiceTest test
```

Run API integration tests:
```bash
mvnw.cmd -Dtest=StudentApiIntegrationTest test
```

Reports are generated under `target/surefire-reports/`.

## 2. Run the application with MySQL

Create the database:
```sql
CREATE DATABASE testdb;
```

Set environment variables (PowerShell example):
```powershell
$env:DB_URL="jdbc:mysql://localhost:3307/testdb"
$env:DB_USERNAME="root"
$env:DB_PASSWORD="system"
$env:JWT_SECRET="<your-base64-encoded-secret-at-least-32-bytes>"
```

Generate a suitable Base64 secret (PowerShell):
```powershell
$bytes = New-Object byte[] 64
[System.Security.Cryptography.RandomNumberGenerator]::Fill($bytes)
[Convert]::ToBase64String($bytes)
```

Start the app:
```bat
mvnw.cmd spring-boot:run
```

Base URL: `http://localhost:8081`

The default datasource values in `application.yaml` are for the original local classroom setup. Change them using environment variables when needed. The fallback JWT secret is for local learning only; always set `JWT_SECRET` outside local demos.

## 3. Authentication flow

### Register
`POST /api/auth/register`
```json
{
  "username": "student1",
  "email": "student1@example.com",
  "password": "Password123"
}
```
Expected: `201 Created`.

### Login
`POST /api/auth/login`
```json
{
  "username": "student1",
  "password": "Password123"
}
```
Expected: `200 OK`, response contains `token`.

Copy the token and send it on protected APIs as:
`Authorization: Bearer <token>`.
Registration creates a USER. ADMIN-only classroom APIs require a database user whose role is `ADMIN`; do not expose public role selection in registration.

## 4. Student API catalogue

All `/api/students/**` routes require a valid JWT.

| Method | Endpoint | Purpose | Success |
|---|---|---|---|
| GET | `/api/students` | List students | 200 |
| GET | `/api/students?page=0&size=10` | Paginated list | 200 |
| GET | `/api/students?name=rah` | Search by name | 200 |
| GET | `/api/students/{id}` | Get one student | 200 / 404 |
| POST | `/api/students` | Create student | 201 |
| PUT | `/api/students/{id}` | Replace student fields | 200 / 404 |
| PATCH | `/api/students/{id}` | Partially update provided fields | 200 / 404 |
| DELETE | `/api/students/{id}` | Delete student | 204 / 404 |
| GET | `/api/students/getall` | Original legacy list route | 200 |
| POST | `/api/students/addStudent` | Original legacy create route | 200 |
| POST | `/api/students/updateStudent` | Original legacy update route | 200 |
| GET | `/api/students/info/{id}` | Original legacy get-by-id route | 200 / 404 |
| GET | `/api/students/search?name=Rahul` | Search route | 200 |

Create/replace request:
```json
{
  "name": "Rahul",
  "age": 22,
  "city": "Noida",
  "email": "rahul@example.com",
  "marks": 85
}
```

PATCH example:
```json
{
  "city": "Greater Noida",
  "marks": 90
}
```

Validation rules: name and city are required; age must be positive; email is required and must be valid; marks must be between 0 and 100. Pagination accepts page >= 0 and size from 1 to 100.

## 5. Security practice APIs

| Method | Endpoint | Access |
|---|---|---|
| GET | `/api/create/hello` | ADMIN only |
| POST | `/api/create/add` | ADMIN only (URL security) |
| GET | `/api/create/learn` | ADMIN only (URL security) |

Expected security cases:

- No token on protected route: 401
- Invalid/expired token: 401
- Valid USER token on ADMIN route: 403
- Valid ADMIN token on ADMIN route: 200

## 6. Included automated tests

- `StudentServiceTest`: Mockito unit tests for find, missing record, create, update and delete.
- `StudentApiIntegrationTest`: full Spring context + MockMvc + H2 tests for JWT-required access, CRUD, validation, 404, role-based access, login success and login failure.
- `StudentApplicationTests`: application context smoke test.

Test database configuration is in `src/test/resources/application-test.yaml`; tests do not use or modify MySQL data.

## 7. Test case writing method (for students)

For each requirement:
1. Read the requirement and identify the expected behavior.
2. Identify positive, negative, boundary and security scenarios.
3. Write preconditions and test data.
4. Record request method, URL, headers and body.
5. Define expected HTTP status and response body.
6. Execute the test and record actual result as Pass/Fail.
7. Add a regression test for every defect fixed.

Example test case:

| Field | Value |
|---|---|
| ID | TC_STU_001 |
| Scenario | Create a student with valid details |
| Preconditions | App running; registered user; valid JWT |
| Request | POST `/api/students` |
| Data | Rahul, 22, Noida, rahul@example.com, 85 |
| Expected | 201 Created; response contains generated id and student fields |

## 8. Code coverage

The project includes JaCoCo. Run:
```bash
mvnw.cmd clean test
```

When the JaCoCo plugin is configured, open `target/site/jacoco/index.html`.

Coverage indicates executed lines/branches; it does not prove that assertions are meaningful or requirements are fully tested.

## Notes

- Legacy `/api/students/...` endpoints have been retained so earlier lessons and Postman requests do not immediately break.
- `StudentService.getAllStudents()` and `/infoall` remain static DTO demonstration endpoints from the original project; use `/api/students` for database-backed CRUD.
- The test suite uses H2 and a test-only JWT secret. It does not need a running MySQL server.
