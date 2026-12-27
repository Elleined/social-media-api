# BRIEF.md

## Purpose & Scope

`social-media-api` is a Spring Boot REST and WebSocket backend providing core social media functionality: user authentication (JWT), posts, comments, replies, reactions, mentions, hashtags, comment voting and pinning, blocking, saving, sharing, notes, stories, friend requests, following, and real-time notifications. It does not include a frontend UI.

## Core Flows & Endpoints

- Base context path: `/api/v1/sma`
- Auth: Stateless JWT login and registration (`/login/**`, `/register/**`) validated by `JWTFilter` and `SecurityConfiguration`.
- Domain controllers: organized under `controller/` by feature (`post`, `comment`, `reply`, `reaction`, `note`, `story`, `user`, `block`, `emoji`, `notification`, etc.).
- Real-time delivery: Spring WebSocket (`config/WSConfig.java`, `ws/`).
- Persistence: MySQL 8.0 via Spring Data JPA and Hibernate.
- Health & info: `/api/v1/sma/actuator/health` (exposed read-only alongside `info`).

## Key Design Decisions

- **Build & Runtime:** Migrated from Maven / Java 21 (with preview `STR` templates) to Gradle 9.9.4 (Groovy DSL), Java 25, and Spring Boot 4.2.0 (modular starters + Springdoc `3.3.0`).
- **Virtual Threads:** Enabled (`spring.threads.virtual.enabled=true`).
- **CORS:** Centralized in `CORSConfig` driven by the `ALLOWED_ORIGINS` environment variable (comma-separated, no spaces).
- **Static Analysis:** Error Prone + NullAway configured in `build.gradle` (`WARN` severity while legacy Lombok/MapStruct types adopt JSpecify nullability).
- **Container Hardening:** `deployment/prod/docker-compose.yaml` runs the API non-root with a read-only filesystem, dropped Linux capabilities, resource limits, log rotation, and a `127.0.0.1` healthcheck.

## Operations Snapshot

- **Development:** IDE run on port `8090` using `deployment/dev/.env` (copied from `.env.example`).
- **Production:** Docker Compose in `deployment/prod/` on port `8091` with MySQL 8.0 (`deployment/prod/.env`).
- **Known Gotchas:**
  - Root `.env` and `mysql.env` are still tracked in existing Git history until explicitly untracked after migration.
  - GitHub topics and SonarQube Cloud tags/notifications/badges require `gh` CLI and `SONAR_TOKEN` to be configured.
