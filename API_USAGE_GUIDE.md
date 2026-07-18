# University Maintenance Request System — API Usage Guide

This guide walks through the complete lifecycle of the system, from creating your first account
all the way through submitting a maintenance request, assigning it to an officer, and resolving it.
Every step includes the exact API call, what to send, and what to expect back.

---

## Table of Contents

1. [Understanding the System](#1-understanding-the-system)
2. [Base URL & Headers](#2-base-url--headers)
3. [Step 1 — Registration](#3-step-1--registration)
4. [Step 2 — Login](#4-step-2--login)
5. [Step 3 — Explore Categories](#5-step-3--explore-categories)
6. [Step 4 — Submit a Service Request](#6-step-4--submit-a-service-request)
7. [Step 5 — Upload Evidence (Optional)](#7-step-5--upload-evidence-optional)
8. [Step 6 — Track Your Request](#8-step-6--track-your-request)
9. [Step 7 — Admin Assigns an Officer](#9-step-7--admin-assigns-an-officer)
10. [Step 8 — Officer Views Their Assignments](#10-step-8--officer-views-their-assignments)
11. [Step 9 — Officer Updates the Status](#11-step-9--officer-updates-the-status)
12. [Step 10 — View the Full Audit Trail](#12-step-10--view-the-full-audit-trail)
13. [Step 11 — Admin Generates a Report](#13-step-11--admin-generates-a-report)
14. [Step 12 — Admin Manages Users](#14-step-12--admin-manages-users)
15. [Step 13 — Admin Manages Categories](#15-step-13--admin-manages-categories)
16. [Request Status Flow](#16-request-status-flow)
17. [Role Permissions Summary](#17-role-permissions-summary)
18. [Error Reference](#18-error-reference)

---

## 1. Understanding the System

The system has **three roles**. Each role sees and can do different things.

| Role | Who | What they can do |
|---|---|---|
| `STUDENT` or `STAFF` | Students, lecturers, admin staff | Register, submit requests, track their own requests, upload evidence |
| `OFFICER` | Maintenance workers | View their assigned jobs, update job status as they work |
| `ADMIN` | System administrators | Everything — manage users, assign officers to requests, view all requests, export reports, manage categories |

**The default admin account** (seeded on first startup):
- Email: `admin@university.edu`
- Password: `Admin@1234`

---

## 2. Base URL & Headers

All API calls go to:

```
http://localhost:8080
```

Every request that requires authentication must include this header:

```
Authorization: Bearer <your_token_here>
```

Every request that sends a body (POST, PATCH) must include:

```
Content-Type: application/json
```

---

## 3. Step 1 — Registration

Anyone can create an account. You choose your role at registration time.

**Endpoint:**
```
POST /api/auth/register
```

**Body:**
```json
{
  "name": "Amara Johnson",
  "email": "amara.johnson@university.edu",
  "password": "Secure@123",
  "role": "STUDENT",
  "phone": "08012345678",
  "department": "Faculty of Engineering"
}
```

> **Role options:** `STUDENT`, `STAFF`, `OFFICER`, `ADMIN`
>
> **Password rules:** Minimum 8 characters, must contain at least one uppercase letter,
> one digit, and one special character (e.g. `@`, `#`, `$`, `!`).

**Successful Response — 201 Created:**
```json
{
  "id": 2,
  "name": "Amara Johnson",
  "email": "amara.johnson@university.edu",
  "phone": "08012345678",
  "role": "STUDENT",
  "department": "Faculty of Engineering",
  "enabled": true,
  "createdAt": "2026-07-11T10:00:00"
}
```

> Notice that the password is **never returned** in any response. It is stored
> as a secure bcrypt hash in the database.

---

**Registering a Maintenance Officer:**
```json
{
  "name": "Chukwuemeka Obi",
  "email": "c.obi@university.edu",
  "password": "Officer@456",
  "role": "OFFICER",
  "department": "Facilities Management"
}
```

---

## 4. Step 2 — Login

After registering, you need to log in to get a **JWT token**. This token is your
proof of identity for every subsequent API call. It is valid for **24 hours**.

**Endpoint:**
```
POST /api/auth/login
```

**Body:**
```json
{
  "email": "amara.johnson@university.edu",
  "password": "Secure@123"
}
```

**Successful Response — 200 OK:**
```json
{
  "token": "eyJhbGciOiJIUzM4NCJ9.eyJzdWIiOiJhbWFyYS5qb2huc29u...",
  "tokenType": "Bearer",
  "user": {
    "id": 2,
    "name": "Amara Johnson",
    "email": "amara.johnson@university.edu",
    "role": "STUDENT",
    "department": "Faculty of Engineering",
    "enabled": true,
    "createdAt": "2026-07-11T10:00:00"
  }
}
```

> **Save the `token` value.** You will include it in the `Authorization` header
> for all future requests. Example:
> ```
> Authorization: Bearer eyJhbGciOiJIUzM4NCJ9...
> ```

---

**Check who you are logged in as at any time:**

```
GET /api/auth/me
Authorization: Bearer <token>
```

Returns the full profile of the currently authenticated user.

---

## 5. Step 3 — Explore Categories

Before submitting a request, you need to know the category ID for the type of
problem you are reporting. Categories are public — **no login required**.

**Endpoint:**
```
GET /api/categories
```

**Response:**
```json
[
  { "id": 1, "name": "Electrical",         "description": "Faulty wiring, power outages, broken sockets",         "active": true },
  { "id": 2, "name": "Plumbing",           "description": "Leaking pipes, blocked drains, water supply issues",    "active": true },
  { "id": 3, "name": "Furniture",          "description": "Damaged chairs, tables, shelves, or doors",             "active": true },
  { "id": 4, "name": "Internet / Network", "description": "Wi-Fi outages, network port issues, connectivity problems", "active": true },
  { "id": 5, "name": "Classroom Equipment","description": "Projectors, whiteboards, air conditioning, lighting",   "active": true },
  { "id": 6, "name": "Hostel",             "description": "Hostel room maintenance and general repairs",           "active": true },
  { "id": 7, "name": "Cleaning",           "description": "Sanitation and general cleaning requests",              "active": true },
  { "id": 8, "name": "Other",              "description": "General maintenance not covered by other categories",   "active": true }
]
```

Note the `id` of the category that matches your problem. You will use it in the next step.

---

## 6. Step 4 — Submit a Service Request

Now you can submit your maintenance request. Only `STUDENT`, `STAFF`, and `ADMIN` users can do this.

**Endpoint:**
```
POST /api/requests
Authorization: Bearer <token>
```

**Body:**
```json
{
  "title": "Leaking pipe in female hostel bathroom",
  "description": "There is a burst pipe under the sink in bathroom 3B of the female hostel block C. Water has been flooding the floor since yesterday morning and it is causing a hygiene hazard.",
  "categoryId": 2,
  "location": "Female Hostel, Block C, Bathroom 3B",
  "priority": "HIGH"
}
```

**Field explanations:**

| Field | Required | Description |
|---|---|---|
| `title` | Yes | A short, clear summary of the problem (5–200 characters) |
| `description` | Yes | Full details — the more information you give, the faster it gets resolved (min 10 characters) |
| `categoryId` | Yes | The ID from the categories list (e.g. `2` for Plumbing) |
| `location` | Yes | Exact location so the officer can find it without asking |
| `priority` | No | `LOW`, `MEDIUM` (default), `HIGH`, or `URGENT` |

**Successful Response — 201 Created:**
```json
{
  "id": 1,
  "title": "Leaking pipe in female hostel bathroom",
  "description": "There is a burst pipe under the sink in bathroom 3B...",
  "categoryId": 2,
  "categoryName": "Plumbing",
  "location": "Female Hostel, Block C, Bathroom 3B",
  "status": "PENDING",
  "priority": "HIGH",
  "submitter": {
    "id": 2,
    "name": "Amara Johnson",
    "email": "amara.johnson@university.edu",
    "role": "STUDENT"
  },
  "evidenceUrl": null,
  "createdAt": "2026-07-11T10:05:00",
  "updatedAt": "2026-07-11T10:05:00"
}
```

> The request is created with status `PENDING`. It stays in this state until
> an administrator assigns a maintenance officer to it.
>
> Note the **`id`** field (e.g. `1`) — you will use this to track and reference
> your request going forward.

---

## 7. Step 5 — Upload Evidence (Optional)

You can attach a photo of the problem to help the maintenance officer understand
the severity before they arrive. Supported formats: JPEG, PNG, WEBP, GIF. Maximum size: 10MB.

**Endpoint:**
```
POST /api/requests/{id}/upload
Authorization: Bearer <token>
Content-Type: multipart/form-data
```

Replace `{id}` with your request ID (e.g. `1`).

**Form field:**
```
file = <your image file>
```

**Example using curl:**
```bash
curl -X POST http://localhost:8080/api/requests/1/upload \
  -H "Authorization: Bearer <token>" \
  -F "file=@/path/to/your/photo.jpg"
```

**Successful Response — 200 OK:**
```json
{
  "id": 1,
  "title": "Leaking pipe in female hostel bathroom",
  "evidenceUrl": "/uploads/a3f92c1d-5b4e-4a7f-b123-abc456def789.jpg",
  "status": "PENDING",
  ...
}
```

> The `evidenceUrl` is now populated. The image is accessible at:
> `http://localhost:8080/uploads/a3f92c1d-5b4e-4a7f-b123-abc456def789.jpg`

---

## 8. Step 6 — Track Your Request

As a student or staff member, you can list all requests you have submitted and
check their current status at any time.

**List all your requests:**
```
GET /api/requests
Authorization: Bearer <token>
```

> Students and staff automatically see **only their own requests**. Admins and
> officers see all requests.

**Response:**
```json
{
  "content": [
    {
      "id": 1,
      "title": "Leaking pipe in female hostel bathroom",
      "status": "PENDING",
      "priority": "HIGH",
      "categoryName": "Plumbing",
      "location": "Female Hostel, Block C, Bathroom 3B",
      "createdAt": "2026-07-11T10:05:00",
      "updatedAt": "2026-07-11T10:05:00"
    }
  ],
  "page": 0,
  "size": 20,
  "totalElements": 1,
  "totalPages": 1,
  "last": true
}
```

---

**Filter and search your requests:**

You can narrow down results using query parameters:

```
GET /api/requests?status=PENDING
GET /api/requests?priority=HIGH
GET /api/requests?categoryId=2
GET /api/requests?keyword=pipe
GET /api/requests?status=IN_PROGRESS&page=0&size=10
```

| Parameter | Description | Example |
|---|---|---|
| `status` | Filter by status | `PENDING`, `ASSIGNED`, `IN_PROGRESS`, `COMPLETED`, `REJECTED` |
| `priority` | Filter by priority | `LOW`, `MEDIUM`, `HIGH`, `URGENT` |
| `categoryId` | Filter by category | `2` |
| `keyword` | Search in title, description, location | `pipe` |
| `page` | Page number (starts at 0) | `0` |
| `size` | Results per page | `20` |

---

**View a single request in full detail:**
```
GET /api/requests/1
Authorization: Bearer <token>
```

---

## 9. Step 7 — Admin Assigns an Officer

Once a request is submitted, an administrator reviews it and assigns a maintenance
officer to handle it. This transitions the request from `PENDING` to `ASSIGNED`.

**First, the admin lists all users to find an available officer:**
```
GET /api/users?role=OFFICER
Authorization: Bearer <admin_token>
```

**Response:**
```json
{
  "content": [
    {
      "id": 3,
      "name": "Chukwuemeka Obi",
      "email": "c.obi@university.edu",
      "role": "OFFICER",
      "department": "Facilities Management"
    }
  ],
  "totalElements": 1
}
```

---

**Assign the officer to the request:**

```
POST /api/assignments
Authorization: Bearer <admin_token>
```

**Body:**
```json
{
  "requestId": 1,
  "officerId": 3,
  "notes": "Please attend to this urgently. The hostel director has reported this personally."
}
```

**Field explanations:**

| Field | Required | Description |
|---|---|---|
| `requestId` | Yes | The ID of the service request to assign |
| `officerId` | Yes | The user ID of the maintenance officer |
| `notes` | No | Private notes from the admin to the officer |

**Successful Response — 201 Created:**
```json
{
  "id": 1,
  "request": {
    "id": 1,
    "title": "Leaking pipe in female hostel bathroom",
    "status": "ASSIGNED",
    "priority": "HIGH"
  },
  "officer": {
    "id": 3,
    "name": "Chukwuemeka Obi",
    "role": "OFFICER"
  },
  "assignedBy": {
    "id": 1,
    "name": "System Administrator",
    "role": "ADMIN"
  },
  "assignedAt": "2026-07-11T10:30:00",
  "notes": "Please attend to this urgently..."
}
```

> The request status has automatically changed from `PENDING` → `ASSIGNED`.
> This change is also recorded in the audit trail with a timestamp and the
> admin's name.

---

**View all assignments (admin only):**
```
GET /api/assignments
Authorization: Bearer <admin_token>
```

---

## 10. Step 8 — Officer Views Their Assignments

The maintenance officer logs in and checks what jobs have been assigned to them.

**Login as the officer:**
```
POST /api/auth/login
```
```json
{
  "email": "c.obi@university.edu",
  "password": "Officer@456"
}
```

---

**View my assigned jobs:**
```
GET /api/assignments/my
Authorization: Bearer <officer_token>
```

**Response:**
```json
{
  "content": [
    {
      "id": 1,
      "request": {
        "id": 1,
        "title": "Leaking pipe in female hostel bathroom",
        "description": "There is a burst pipe under the sink in bathroom 3B...",
        "categoryName": "Plumbing",
        "location": "Female Hostel, Block C, Bathroom 3B",
        "status": "ASSIGNED",
        "priority": "HIGH",
        "evidenceUrl": "/uploads/a3f92c1d-5b4e-4a7f-b123-abc456def789.jpg",
        "submitter": {
          "name": "Amara Johnson",
          "email": "amara.johnson@university.edu"
        },
        "createdAt": "2026-07-11T10:05:00"
      },
      "assignedAt": "2026-07-11T10:30:00",
      "notes": "Please attend to this urgently..."
    }
  ],
  "totalElements": 1
}
```

> The officer can see the full request details, including the submitter's contact
> information, the exact location, priority level, and the evidence photo if one
> was uploaded.

---

## 11. Step 9 — Officer Updates the Status

As the officer works on the job, they update the status to reflect progress.
This keeps the submitter and admin informed in real time.

**Endpoint:**
```
PATCH /api/requests/{id}/status
Authorization: Bearer <officer_token>
```

---

**Mark as In Progress (officer has started the work):**
```json
{
  "status": "IN_PROGRESS",
  "comment": "Arrived at location. Confirmed burst pipe under sink. Shutting off the water valve now and replacing the pipe joint."
}
```

**Response — 200 OK:**
```json
{
  "id": 1,
  "title": "Leaking pipe in female hostel bathroom",
  "status": "IN_PROGRESS",
  "updatedAt": "2026-07-11T11:00:00"
}
```

---

**Mark as Completed (job is done):**
```json
{
  "status": "COMPLETED",
  "comment": "Pipe joint replaced. Water flow restored. Area cleaned and dried. No further leakage observed after a 10-minute check."
}
```

---

**Mark as Rejected (if the request cannot be actioned):**

Only an admin or officer can reject a request. A reason must be provided.

```json
{
  "status": "REJECTED",
  "comment": "This area falls under the purview of the external contractor, not internal maintenance. Please contact facilities@contractor.com."
}
```

> **The `comment` field is important.** It becomes part of the permanent audit
> record and tells the submitter exactly what happened.

---

## 12. Step 10 — View the Full Audit Trail

Every status change on a request is recorded permanently — who changed it, when,
what it changed from and to, and any comment they left. This creates a complete
history of the request from submission to resolution.

**Endpoint:**
```
GET /api/requests/{id}/audit
Authorization: Bearer <token>
```

**Response (newest first):**
```json
[
  {
    "id": 3,
    "oldStatus": "IN_PROGRESS",
    "newStatus": "COMPLETED",
    "comment": "Pipe joint replaced. Water flow restored...",
    "changedBy": {
      "name": "Chukwuemeka Obi",
      "role": "OFFICER"
    },
    "changedAt": "2026-07-11T12:45:00"
  },
  {
    "id": 2,
    "oldStatus": "ASSIGNED",
    "newStatus": "IN_PROGRESS",
    "comment": "Arrived at location. Confirmed burst pipe...",
    "changedBy": {
      "name": "Chukwuemeka Obi",
      "role": "OFFICER"
    },
    "changedAt": "2026-07-11T11:00:00"
  },
  {
    "id": 1,
    "oldStatus": null,
    "newStatus": "PENDING",
    "comment": "Request submitted",
    "changedBy": {
      "name": "Amara Johnson",
      "role": "STUDENT"
    },
    "changedAt": "2026-07-11T10:05:00"
  }
]
```

> Reading from bottom to top gives you the complete chronological story:
> submitted → assigned → in progress → completed.

---

## 13. Step 11 — Admin Generates a Report

Admins can export all service requests to a CSV file for reporting purposes —
useful for monthly reviews, resource planning, or presenting to management.

**Export all requests:**
```
GET /api/reports/export
Authorization: Bearer <admin_token>
```

**Export only completed requests:**
```
GET /api/reports/export?status=COMPLETED
Authorization: Bearer <admin_token>
```

> The response is a downloadable `.csv` file with columns:
> `ID, Title, Category, Location, Status, Priority, Submitter, Submitted At, Updated At`

**Status filter options:** `PENDING`, `ASSIGNED`, `IN_PROGRESS`, `COMPLETED`, `REJECTED`

---

## 14. Step 12 — Admin Manages Users

Admins have full control over user accounts.

**List all users (paginated):**
```
GET /api/users
Authorization: Bearer <admin_token>
```

**Filter by role:**
```
GET /api/users?role=OFFICER
GET /api/users?role=STUDENT
```

**Get a specific user:**
```
GET /api/users/3
Authorization: Bearer <admin_token>
```

**Disable a user account** (they cannot log in while disabled):
```
PATCH /api/users/3/disable
Authorization: Bearer <admin_token>
```

**Re-enable a user account:**
```
PATCH /api/users/3/enable
Authorization: Bearer <admin_token>
```

**Permanently delete a user:**
```
DELETE /api/users/3
Authorization: Bearer <admin_token>
```

---

## 15. Step 13 — Admin Manages Categories

Admins can add new request categories and deactivate ones that are no longer needed.
Deactivated categories are hidden from students but preserved for historical records.

**Create a new category:**
```
POST /api/categories
Authorization: Bearer <admin_token>
```
```json
{
  "name": "HVAC",
  "description": "Heating, ventilation, and air conditioning issues"
}
```

**List all categories including inactive (admin view):**
```
GET /api/categories/all
Authorization: Bearer <admin_token>
```

**List only active categories (public — no login needed):**
```
GET /api/categories
```

**Deactivate a category:**
```
PATCH /api/categories/5/deactivate
Authorization: Bearer <admin_token>
```

**Reactivate a category:**
```
PATCH /api/categories/5/activate
Authorization: Bearer <admin_token>
```

---

## 16. Request Status Flow

A request moves through these statuses in order:

```
  [Submitter registers and logs in]
             │
             ▼
         PENDING  ◄─── Request submitted, waiting for admin review
             │
             │  Admin assigns an officer
             ▼
        ASSIGNED  ◄─── Officer has been notified and assigned
             │
             │  Officer begins work
             ▼
       IN_PROGRESS ◄─── Work is actively being carried out
             │
      ┌──────┴──────┐
      │             │
      ▼             ▼
  COMPLETED      REJECTED
(job done)   (cannot be actioned)
```

**Who can change status:**

| Transition | Who |
|---|---|
| → PENDING | Automatic on submission |
| PENDING → ASSIGNED | Admin only |
| ASSIGNED → IN_PROGRESS | Officer or Admin |
| IN_PROGRESS → COMPLETED | Officer or Admin |
| Any → REJECTED | Officer or Admin |

---

## 17. Role Permissions Summary

| Action | STUDENT/STAFF | OFFICER | ADMIN |
|---|---|---|---|
| Register | ✅ | ✅ | ✅ |
| Login | ✅ | ✅ | ✅ |
| View own profile (`/me`) | ✅ | ✅ | ✅ |
| Browse categories (public) | ✅ | ✅ | ✅ |
| Submit service request | ✅ | ❌ | ✅ |
| View own requests | ✅ | ❌ | ✅ (all) |
| Upload evidence | ✅ | ❌ | ✅ |
| View all requests | ❌ | ❌ | ✅ |
| View audit trail | ✅ | ✅ | ✅ |
| View my assignments | ❌ | ✅ | ❌ |
| Update request status | ❌ | ✅ | ✅ |
| Assign officer to request | ❌ | ❌ | ✅ |
| View all assignments | ❌ | ❌ | ✅ |
| Manage users | ❌ | ❌ | ✅ |
| Create/manage categories | ❌ | ❌ | ✅ |
| Export CSV report | ❌ | ❌ | ✅ |
| Delete requests | ❌ | ❌ | ✅ |

---

## 18. Error Reference

All errors follow this consistent structure:

```json
{
  "status": 400,
  "error": "Bad Request",
  "message": "A category with that name already exists",
  "timestamp": "2026-07-11T10:00:00",
  "fieldErrors": null
}
```

For validation errors, `fieldErrors` is populated with the specific field and message:

```json
{
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "timestamp": "2026-07-11T10:00:00",
  "fieldErrors": {
    "email": "must be a well-formed email address",
    "password": "Password must be at least 8 characters"
  }
}
```

**Common HTTP status codes:**

| Code | Meaning | Common Cause |
|---|---|---|
| `200 OK` | Success | GET, PATCH requests succeeded |
| `201 Created` | Resource created | POST requests succeeded |
| `204 No Content` | Deleted | DELETE requests succeeded |
| `400 Bad Request` | Invalid input | Missing fields, duplicate name, invalid enum value |
| `401 Unauthorized` | Not authenticated | Missing or expired JWT token |
| `403 Forbidden` | Not allowed | Your role does not have permission for this action |
| `404 Not Found` | Does not exist | Wrong ID in the URL |
| `500 Internal Server Error` | Server crash | Unexpected error — check application logs |

---

## Quick Reference — Complete Flow

```
1.  POST /api/auth/register          → Create your account
2.  POST /api/auth/login             → Get your JWT token
3.  GET  /api/categories             → Find the right category ID
4.  POST /api/requests               → Submit your request (returns request ID)
5.  POST /api/requests/{id}/upload   → Attach a photo (optional)
6.  GET  /api/requests               → Check your request status anytime

--- Admin side ---
7.  GET  /api/users?role=OFFICER     → Find an available officer
8.  POST /api/assignments            → Assign officer to request
9.  GET  /api/assignments            → Monitor all active assignments

--- Officer side ---
10. GET  /api/assignments/my         → See your assigned jobs
11. PATCH /api/requests/{id}/status  → Update: IN_PROGRESS, then COMPLETED

--- Reporting ---
12. GET  /api/requests/{id}/audit    → Full history of a request
13. GET  /api/reports/export         → Download CSV of all requests
```

---

*API documentation is also available interactively at:*
`http://localhost:8080/swagger-ui.html`
*(Start the application first, then open the link in your browser.)*
