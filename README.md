# Exam Scheduler & Resource Manager

Spring Boot 3 application for creating conflict-free examination timetables, allocating rooms/seats, and assigning invigilators.

## Features
- Admin CRUD for students, exams, faculty, rooms, time slots, and registrations
- Welsh-Powell graph coloring for student conflicts
- Room, student-seat, and faculty allocation
- Draft, validation, publish/unpublish, CSV export
- PostgreSQL with Flyway, Spring Security, Thymeleaf/Bootstrap

## Architecture
- `controller`: MVC and REST endpoints
- `service`: transactions and timetable generation
- `repository`: Spring Data JPA
- `entity`: normalized persistence model
- `scheduler`: deterministic graph coloring
- `dto`: generation diagnostics

```mermaid
flowchart LR
  A[Students/Registrations] --> B[Conflict Graph]
  B --> C[Welsh-Powell Coloring]
  C --> D[Chronological Slots]
  D --> E[Room + Seat Allocation]
  E --> F[Faculty Assignment]
  F --> G[Draft Validation]
  G -->|valid| H[Publish]
```

## Scheduling algorithm
A vertex represents an active exam with registrations. An edge exists when one or more students are registered for both exams. Vertices are ordered by descending degree and deterministic exam ID tie-breaker, then assigned the lowest available color not used by an already colored neighbor. Colors map to chronological active slots.

The result is independently validated for adjacent-vertex conflicts. This is a heuristic: Welsh-Powell does not guarantee the minimum number of colors or success where a valid schedule may exist.

Exams must fit in a slot. Rooms are active and capacity-constrained. Room allocations do not overlap. Each registered student gets one seat. Faculty are assigned once per allocated room and cannot overlap duties.

## Local setup
Prerequisites: Java 21, Maven, PostgreSQL 14+.

```powershell
createdb exam_scheduler
copy .env.example .env
.\mvnw.cmd spring-boot:run
```

Set `ADMIN_USERNAME` and `ADMIN_PASSWORD`. The default local password is `change-me`; always change it for shared environments.

PostgreSQL configuration supports `SPRING_DATASOURCE_*`, `DATABASE_URL`, or `DB_HOST/DB_PORT/DB_NAME/DB_USERNAME/DB_PASSWORD`.

## Tests/build
```powershell
.\mvnw.cmd test
.\mvnw.cmd package
```

Docker:
```powershell
docker build -t exam-scheduler .
docker run --rm -p 8080:8080 -e SPRING_DATASOURCE_URL=jdbc:postgresql://host.docker.internal:5432/exam_scheduler -e SPRING_DATASOURCE_USERNAME=postgres -e SPRING_DATASOURCE_PASSWORD=postgres -e ADMIN_USERNAME=admin -e ADMIN_PASSWORD=change-me exam-scheduler
```

## Render deployment
1. Create a managed PostgreSQL database.
2. Create a separate Docker Web Service from this repository.
3. Set `SPRING_PROFILES_ACTIVE=prod`, `ADMIN_USERNAME`, `ADMIN_PASSWORD`, and database variables.
   - Preferred: set `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, and `SPRING_DATASOURCE_PASSWORD` from the managed database credentials.
   - Alternatively, set `DATABASE_URL`; the application normalizes Render's PostgreSQL URI.
4. Render sets `PORT`; the application binds to it.
5. Deploy and check `/actuator/health`.

## Example API
- `POST /api/timetables/generate?startDate=2026-01-10&endDate=2026-01-12`
- `POST /api/timetables/{id}/publish`
- `POST /api/registrations`
- `GET /api/students`

## Screenshots
Add screenshots of Dashboard, Timetable, and Generate pages here.
