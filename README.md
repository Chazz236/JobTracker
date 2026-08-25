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

**A containerized full-stack app for tracking job applications, built as a hands-on way to learn current production patterns end to end.**

</div>

---

## Why I Built This

I needed a real tool to keep my own job search organized, and I wanted a project where I could learn the patterns I kept seeing in job postings rather than just reading about them. So I built Job Tracker as both: a practical application I actually use, and a sandbox for working through the full lifecycle of a modern web app.

The goal was to go past basic CRUD and get hands-on with the things that separate a tutorial project from production code: clean separation between API contracts and database entities, efficient relational queries, centralized error handling, server-side data caching, and containerization that lets the whole stack run with a single command.

---

## Screenshots

<!--
Add screenshots below. Example:

![Dashboard](docs/screenshots/dashboard.png)

![Analytics](docs/screenshots/analytics.png)

![Applications](docs/screenshots/applications.png)
-->

_Screenshots coming soon._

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

The backend follows a layered structure (controller → service → repository) with DTOs forming the boundary between the API and the JPA entities, so the database schema is never exposed directly to clients. The frontend keeps server state in TanStack Query rather than local component state, which handles caching and keeps the UI in sync with the database after mutations.

---

## Features

### Job Application Management
- Full CRUD for job applications (create, read, update, delete)
- Each job tracks title, company, location, applied date, and status
- Application status modeled as a lifecycle: `APPLIED → INTERVIEWING → OFFERED → ACCEPTED / REJECTED`

### Company Tracking
- Jobs link to companies in a many-to-one relationship
- Companies store an optional career-page link, surfaced as a clickable link in the table
- Get-or-create logic reuses existing companies instead of duplicating them

### Data Table
- Sortable columns, global search, and status filtering (client-side)
- Built on shadcn/ui with a sidebar layout and routed pages

### Analytics
- **Summary metrics** — total applications, applications this week, weekly average, and days since the last application, computed server-side with JPQL aggregation
- **Status breakdown** — a donut chart of applications by status with the total shown in the center
- **Applications over time** — a trend chart of application activity by date
- **Company and location breakdowns** — applications grouped by company and by location, each split by status
- Served through dedicated summary and detail endpoints, with the frontend composing both

### REST API
- Documented and testable through Swagger UI
- Consistent error responses via a global exception handler (validation errors returned per-field)

---

## Tech Highlights

A few implementation details I put deliberate thought into:

- **Avoiding N+1 queries:** job lookups use `JOIN FETCH` to load the related company in a single query, paired with `open-in-view: false` so lazy loading can't silently fire extra queries during view rendering.
- **DTO boundary:** entities are never serialized directly. Java `record` DTOs define the API contract, with Bean Validation on the request side and Swagger schema annotations for documentation.
- **Aggregation with projections:** analytics are computed in the database using JPQL `GROUP BY` queries mapped onto interface projections, then assembled into response DTOs rather than pulled into memory and counted.
- **Server-state caching:** the frontend uses TanStack Query for fetching and mutations, with cache invalidation on save to keep job, company, and analytics data consistent after writes.
- **Containerized stack:** a multi-stage backend Dockerfile keeps the runtime image small, and Docker Compose brings up the database, API, and UI together.

---

## Quick Start

### Prerequisites
- **Docker Desktop** running
- Ports `5173`, `8080`, and `5432` available

### Run the full stack

```bash
# Clone the repository
git clone https://github.com/Chazz236/JobTracker.git
cd JobTracker

# Build and start the database, backend, and frontend
docker compose up --build
```

### Access

| Service | URL | Description |
|---------|-----|-------------|
| **Frontend** | http://localhost:5173 | React application |
| **Backend API** | http://localhost:8080/api | REST endpoints |
| **Swagger UI** | http://localhost:8080/swagger-ui/index.html | Interactive API docs |
| **Database** | localhost:5432 | PostgreSQL |

---

## Project Structure

```
JobTracker/
├── compose.yaml                 # Orchestrates db + backend + frontend
│
├── backend/                     # Spring Boot REST API
│   ├── Dockerfile               # Multi-stage Maven build → JRE runtime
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

The backend is covered by a JUnit 5 test suite across the repository, service, and controller layers (jobs, companies, and analytics), run with:

```bash
cd backend
./mvnw test
```
