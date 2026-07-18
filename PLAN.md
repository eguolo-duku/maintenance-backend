# University Maintenance Request System — Build Plan

## Project Overview

A full-stack web application replacing the university's manual maintenance complaint process
(phone calls, paper forms, WhatsApp). Students and staff submit service requests; maintenance
officers manage and resolve them; administrators oversee everything and generate reports.

---

## Tech Stack

| Layer | Technology |
|---|---|
| Backend framework | Spring Boot 4.1.0 (Java 21) |
| ORM | Spring Data JPA (Hibernate) |
| Database | PostgreSQL 16 (Docker for local dev) |
| Security | Spring Security + JWT (jjwt) |
| Migrations | Flyway |
| Validation | Jakarta Bean Validation |
| File storage | Local filesystem (configurable path) |
| API docs | SpringDoc OpenAPI (Swagger UI) |
| Export | Apache POI (CSV) / iText (PDF) |
| Testing | JUnit 5, Mockito, MockMvc |
| Frontend | React + TypeScript (Phase 2 — separate project) |

---

## Phase 1: Backend

### Step 1 — Infrastructure Setup
- [ ] Add `docker-compose.yml` with PostgreSQL 16 + pgAdmin
- [ ] Add Flyway, Spring Security, jjwt, SpringDoc, validation to `pom.xml`
- [ ] Configure `application.yaml` with datasource, JPA, JWT secret, file upload path
- [ ] Add `application-dev.yaml` and `application-prod.yaml` profiles

### Step 2 — Package Structure

```
src/main/java/com/eguolo/maintenance/
├── config/
│   ├── SecurityConfig.java          # Spring Security filter chain
│   ├── JwtConfig.java               # JWT properties binding
│   ├── OpenApiConfig.java           # Swagger config
│   └── CorsConfig.java              # CORS for React frontend
├── security/
│   ├── JwtTokenProvider.java        # Generate/validate JWT
│   ├── JwtAuthenticationFilter.java # Per-request JWT filter
│   └── UserDetailsServiceImpl.java  # Load user for Spring Security
├── entity/
│   ├── User.java
│   ├── Role.java (enum: STUDENT, OFFICER, ADMIN)
│   ├── ServiceRequest.java
│   ├── RequestCategory.java
│   ├── Assignment.java
│   └── StatusLog.java
├── repository/
│   ├── UserRepository.java
│   ├── ServiceRequestRepository.java
│   ├── RequestCategoryRepository.java
│   ├── AssignmentRepository.java
│   └── StatusLogRepository.java
├── dto/
│   ├── request/                     # Inbound payloads
│   │   ├── RegisterRequest.java
│   │   ├── LoginRequest.java
│   │   ├── ServiceRequestCreateDto.java
│   │   ├── ServiceRequestUpdateDto.java
│   │   └── AssignmentCreateDto.java
│   └── response/                    # Outbound payloads
│       ├── AuthResponse.java
│       ├── UserResponse.java
│       ├── ServiceRequestResponse.java
│       └── PagedResponse.java
├── service/
│   ├── AuthService.java
│   ├── UserService.java
│   ├── ServiceRequestService.java
│   ├── AssignmentService.java
│   ├── FileStorageService.java
│   └── ReportService.java
├── controller/
│   ├── AuthController.java          # /api/auth/**
│   ├── UserController.java          # /api/users/**
│   ├── ServiceRequestController.java # /api/requests/**
│   ├── AssignmentController.java    # /api/assignments/**
│   └── ReportController.java        # /api/reports/**
└── exception/
    ├── GlobalExceptionHandler.java  # @ControllerAdvice
    ├── ResourceNotFoundException.java
    ├── UnauthorizedException.java
    └── ErrorResponse.java
```

### Step 3 — Database Schema (via Flyway migrations)

```sql
-- V1: users and roles
-- V2: request categories
-- V3: service requests
-- V4: assignments
-- V5: status logs
-- V6: seed data (categories + admin user)
```

**Entities and relationships:**
```
User (id, name, email, password, phone, role, department, created_at)
  └─< ServiceRequest (id, title, description, category_id, location,
                       status, priority, submitter_id, evidence_url, created_at, updated_at)
       └─< Assignment (id, request_id, officer_id, assigned_by, assigned_at, notes)
       └─< StatusLog  (id, request_id, changed_by, old_status, new_status, comment, changed_at)
RequestCategory (id, name, description)
```

**Request status flow:**
```
PENDING → ASSIGNED → IN_PROGRESS → COMPLETED
                                 → REJECTED
```

### Step 4 — API Endpoints

| Method | Path | Role | Description |
|---|---|---|---|
| POST | `/api/auth/register` | Public | Register new user |
| POST | `/api/auth/login` | Public | Login, returns JWT |
| GET | `/api/auth/me` | Any | Current user profile |
| GET | `/api/users` | ADMIN | List all users (paginated) |
| PUT | `/api/users/{id}` | ADMIN | Update user |
| DELETE | `/api/users/{id}` | ADMIN | Delete user |
| POST | `/api/requests` | STUDENT/STAFF | Submit new request |
| GET | `/api/requests` | All | List requests (filtered by role) |
| GET | `/api/requests/{id}` | All | Get request detail |
| PUT | `/api/requests/{id}` | Owner/ADMIN | Update request |
| DELETE | `/api/requests/{id}` | ADMIN | Delete request |
| POST | `/api/requests/{id}/upload` | Owner | Upload evidence image |
| POST | `/api/assignments` | ADMIN | Assign officer to request |
| GET | `/api/assignments/my` | OFFICER | Officer's assigned jobs |
| PUT | `/api/assignments/{id}/status` | OFFICER/ADMIN | Update job status |
| GET | `/api/categories` | Any | List request categories |
| GET | `/api/reports/export` | ADMIN | Export requests to CSV |

### Step 5 — Advanced Features Implemented

1. **JWT authentication** — stateless, with refresh consideration
2. **Role-based access control** — STUDENT, OFFICER, ADMIN via method-level `@PreAuthorize`
3. **File/image upload** — evidence photos stored locally, served via static resource
4. **Search, filter, pagination** — JPA Specification for dynamic query building
5. **Audit trail / status log** — every status change recorded with actor and timestamp
6. **Swagger/OpenAPI docs** — auto-generated at `/swagger-ui.html`

### Step 6 — Testing

- Unit tests for all service classes (Mockito)
- Integration tests for all controller endpoints (MockMvc + `@SpringBootTest`)
- Test containers or H2 in-memory for isolated DB tests

---

## Phase 2: Frontend (separate project — post backend)

- React + TypeScript + Vite
- Tailwind CSS
- React Router for navigation
- Axios for API calls
- React Query for server state
- Role-based routing and dashboards

---

## Execution Order

```
1. docker-compose.yml
2. pom.xml (add dependencies)
3. application.yaml (full config)
4. Flyway migrations (schema + seed)
5. Entities
6. Repositories
7. DTOs
8. Security (JWT filter chain)
9. Services
10. Controllers
11. Exception handler
12. Tests
```
