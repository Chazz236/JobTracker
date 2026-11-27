<div align="center">

# Job Tracker

### A Full-Stack Application for Managing the Job Search

[![Java](https://img.shields.io/badge/Java-21-ED8B00?style=flat&logo=openjdk&logoColor=white)](https://openjdk.org/)
[![Spring Boot](https://img.shields.io/badge/Spring_Boot-3-6DB33F?style=flat&logo=spring-boot&logoColor=white)](https://spring.io/projects/spring-boot)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-17-4169E1?style=flat&logo=postgresql&logoColor=white)](https://www.postgresql.org/)
[![React](https://img.shields.io/badge/React-19-61DAFB?style=flat&logo=react&logoColor=black)](https://react.dev/)
[![TypeScript](https://img.shields.io/badge/TypeScript-5-3178C6?style=flat&logo=typescript&logoColor=white)](https://www.typescriptlang.org/)
[![TanStack Query](https://img.shields.io/badge/TanStack_Query-5-FF4154?style=flat&logo=react-query&logoColor=white)](https://tanstack.com/query)
[![Docker](https://img.shields.io/badge/Docker-Compose-2496ED?style=flat&logo=docker&logoColor=white)](https://www.docker.com/)

**A containerized full-stack app for tracking job applications and search metrics, built with Spring Boot, PostgreSQL, and React.**

</div>

---

## Why I Built This

I started by logging applications in a basic MySQL table, then decided to build a proper full-stack app with PostgreSQL, visual analytics, and company career links to organize my own job search—while using Spring Boot and a modern React stack to practice production patterns end to end.

Instead of stopping at basic CRUD, I wanted hands-on experience with clean API/entity boundaries, relational query efficiency, centralized error handling, server-state caching, and running the full stack locally with Docker Compose.

---

## Screenshots

![Dashboard](docs/screenshots/dashboard.png)

![Analytics](docs/screenshots/analytics.png)

![Applications](docs/screenshots/applications.png)

---

## Skills Demonstrated

| Domain | Technologies & Concepts |
|--------|-------------------------|
| **Backend** | Java 21, Spring Boot, Spring Data JPA, Bean Validation, Lombok |
| **API Design** | REST, Request/Response DTOs (Java records), centralized exception handling, OpenAPI/Swagger documentation |
| **Database** | PostgreSQL, relational modeling, `JOIN FETCH` to avoid N+1 queries, JPQL aggregation with interface projections |
| **Frontend** | React 19, TypeScript, Vite, TanStack Query (server-state caching & mutations), React Router, shadcn/ui, Recharts |
| **DevOps** | Docker multi-stage builds, Docker Compose orchestration across database, API, and UI |

---

## Architecture

```mermaid
graph LR
    subgraph Frontend [React + TypeScript]
        UI[Components<br/>shadcn/ui + Recharts] --> TQ[TanStack Query<br/>cache & mutations]
        TQ --> Axios[Axios Service Layer]
    end

    subgraph Backend [Spring Boot]
        Ctrl[Controllers<br/>+ Swagger] --> Svc[Services]
        Svc --> Repo[JPA Repositories]
        Repo --> Model[JPA Entities<br/>Job, Company]
        Svc -.maps entities to.-> DTO[Request/Response DTOs]
        GEH[Global Exception Handler] -.advises.- Ctrl
    end

    DB[(PostgreSQL)]

    Axios <-->|REST /api| Ctrl
    Model --> DB

    style Frontend fill:#f5f5f5,stroke:#333,stroke-dasharray: 5 5
    style Backend fill:#f5f5f5,stroke:#333,stroke-dasharray: 5 5
    style DB fill:#4169E1,color:#fff
```

The backend follows a layered structure (`controller → service → repository`) using DTOs as a boundary between the REST API and JPA entities so database models are not exposed directly. On the frontend, TanStack Query manages server state, caching, and post-mutation cache invalidation.

---

## Features

### Job Application Management
- Full CRUD for job applications (create, read, update, delete)
- Tracks role title, company, location, applied date, and status
- Models status across a lifecycle: `APPLIED → INTERVIEWING → OFFERED → ACCEPTED / REJECTED`

### Company Tracking
- Links applications to companies in a many-to-one relationship
- Stores an optional career-page URL per company, rendered as a link in the table
- Uses get-or-create logic to reuse existing company records rather than duplicating them

### Data Table
- Sortable columns, global search, and client-side status filtering
- Built with shadcn/ui inside a routed sidebar layout

### Analytics
- **Summary metrics:** Total applications, applications this week, weekly average, and days since the last application, computed server-side via JPQL aggregation
- **Status breakdown:** Donut chart showing counts by status with total applications in the center
- **Applications over time:** Trend chart tracking application volume by date
- **Company and location breakdowns:** Grouped counts by company and location, segmented by status
- Composed in the frontend from dedicated summary and detail API endpoints

### REST API
- Interactive API docs available via Swagger UI
- Centralized exception handling returning consistent error payloads, including per-field validation errors

---

## Tech Highlights

- **Avoiding N+1 Queries:** Job queries use `JOIN FETCH` to load associated `Company` records in one query, paired with `open-in-view: false` to prevent unexpected lazy-loading queries during serialization.
- **DTO Boundary:** Request and response contracts use Java `record` DTOs with Bean Validation and OpenAPI schema annotations instead of exposing JPA entities directly.
- **Database-Side Aggregation:** Analytics use JPQL `GROUP BY` queries with interface projections and assemble response DTOs rather than loading all rows into application memory.
- **Server-State Caching:** TanStack Query handles fetching, caching, and query invalidation across job, company, and analytics views after mutations.
- **Containerized Stack:** Multi-stage backend Dockerfile builds a lean runtime image, and `compose.yaml` orchestrates PostgreSQL, the Spring Boot API, and the React frontend together.

---

## Project Structure

```text
JobTracker/
├── compose.yaml                 # Orchestrates db + backend + frontend
│
├── backend/                     # Spring Boot REST API
│   ├── Dockerfile               # Multi-stage Maven build -> JRE runtime
│   └── src/main/java/com/jobtracker/backend/
│       ├── controller/          # Job, Company, Analytics REST endpoints
│       ├── service/             # Business logic
│       ├── repository/          # Spring Data JPA + custom queries/projections
│       ├── model/               # JPA entities (Job, Company) + JobStatus enum
│       ├── dto/                 # Request/Response records
│       ├── exception/           # GlobalExceptionHandler + custom exceptions
│       └── config/              # OpenAPI configuration
│
└── frontend/                    # React + TypeScript (Vite)
    ├── Dockerfile
    └── src/
        ├── pages/               # Dashboard, Analytics, Applications
        ├── components/
        │   ├── jobs/            # Table, form, dialog, columns
        │   ├── analytics/       # Stat cards + charts
        │   ├── layout/          # Sidebar + routed layout
        │   └── ui/              # shadcn/ui components
        ├── hooks/               # Data-fetching and UI hooks (jobs, companies, analytics)
        ├── services/            # Axios API layer (jobs, companies, analytics)
        └── types/               # Shared TypeScript interfaces
```

---

## Testing

The backend includes a JUnit 5 test suite covering repository, service, and controller layers across jobs, companies, and analytics:

```bash
cd backend
./mvnw test
```

---

## Quick Start

### Prerequisites
- Docker Desktop running
- Ports `5173`, `8080`, and `5432` available

### Run the Full Stack

```bash
# 1. Clone the repository
git clone https://github.com/Chazz236/JobTracker.git
cd JobTracker

# 2. Build and start the database, backend, and frontend
docker compose up --build
```

### Access

| Service | URL | Description |
|---------|-----|-------------|
| **Frontend** | http://localhost:5173 | React application |
| **Backend API** | http://localhost:8080/api | REST endpoints |
| **Swagger UI** | http://localhost:8080/swagger-ui/index.html | Interactive API docs |
| **Database** | localhost:5432 | PostgreSQL |
