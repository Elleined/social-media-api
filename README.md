# social-media-api

REST API that supports social media functionalities including posts, comments, replies, reactions, mentions, hashtags, voting, pinning, blocking, saving, sharing, notes, stories, friend requests, following, and real-time WebSocket notifications.

## Tech Stack

- **Java:** 25 (Eclipse Temurin)
- **Framework:** Spring Boot 4.2.0 (WebMVC, Data JPA, Security, WebSocket, Validation, Actuator)
- **Build Tool:** Gradle Wrapper 9.9.4 (Groovy DSL)
- **Database:** MySQL 8.0
- **API Docs:** Springdoc OpenAPI / Swagger UI (`3.3.0`)
- **Auth:** JWT (`jjwt` `0.12.6`)
- **Mapping & Utilities:** MapStruct (`1.6.3`), Lombok (`1.18.48`), Datafaker (`2.2.2`)
- **Static Analysis:** Error Prone (`2.54.0`) + NullAway (`0.14.4`, JSpecify mode)
- **Containerization:** Docker & Docker Compose

## Prerequisites

- **JDK 25** (with `JAVA_HOME` pointing to the JDK root directory, not `bin/`)
- **MySQL 8.0** (local instance for development, or Docker for production)
- **Docker & Docker Compose** (for production deployment)
- **Git**

> Gradle is managed via the repository's wrapper (`./gradlew` / `.\gradlew.bat`), so a global Gradle installation is not required.

## Project Structure

```text
.
├── .github/
│   ├── dependabot.yml              # Weekly Gradle, GitHub Actions, and Docker updates
│   └── workflows/ci.yml            # CI build, test, and Docker Hub publish workflow
├── deployment/
│   ├── dev/.env.example            # Development environment template (copy to .env)
│   └── prod/
│       ├── .env.example            # Production environment template (copy to .env)
│       └── docker-compose.yaml     # Hardened production Docker Compose stack
├── src/
│   ├── main/                       # Application source code and resources
│   └── test/                       # Test sources and test resources
├── AGENTS.md                       # Instructions for AI coding agents
├── BRIEF.md                        # High-level project brief
├── build.gradle                    # Gradle build configuration
├── Dockerfile                      # Java 25 runtime container image
└── settings.gradle                 # Gradle project settings
```

> Local `.env` files are gitignored. Always copy them from the corresponding `.env.example` template and never commit real credentials.

## Configuration & Environment Variables

### Application Variables

| Variable | Dev Default | Prod Example | Description |
| :--- | :--- | :--- | :--- |
| `PORT` | `8090` | `8091` | HTTP server port |
| `LOG_LEVEL` | `DEBUG` | `INFO` | Log level for `com.elleined.socialmediaapi` |
| `SPRING_OPENAPI_ENABLED` | `true` | `false` | Enables OpenAPI docs and Swagger UI |
| `ALLOWED_ORIGINS` | Localhost frontend origins (comma-separated, no spaces) | `https://your-frontend.example.com` | Allowed CORS origins |
| `MAX_FILE_SIZE` | `3MB` | `3MB` | Max multipart upload file/request size |
| `MYSQL_HOST` | `localhost` | `mysql_server` | MySQL host |
| `MYSQL_PORT` | `3306` | `3306` | MySQL port |
| `MYSQL_DATABASE` | `sma_db` | `sma_db` | MySQL database name |
| `MYSQL_USER` | `root` | `your_db_user` | MySQL username |
| `MYSQL_PASSWORD` | `root` | `your_db_password` | MySQL password |
| `EXPIRATION` | `86400000` | `86400000` | JWT access token expiration (ms) |
| `REFRESH_TOKEN_EXPIRATION` | `86400000` | `86400000` | JWT refresh token expiration (ms) |

### Docker Compose Variables (`deployment/prod/.env`)

| Variable | Default / Example | Description |
| :--- | :--- | :--- |
| `IMAGE_TAG` | `latest` | Docker image tag to pull |
| `CONTAINER_NAME` | `social-media-api` | Application container name |
| `NETWORK_NAME` | `prod-social-media-api-network` | Docker bridge network name |
| `UID` / `GID` | `1000` / `1000` | Host user/group ID for non-root container execution |
| `TZ` | `Asia/Manila` | Container timezone |
| `MYSQL_ROOT_PASSWORD` | `your_mysql_root_password` | Required root password for the MySQL container |
| `MYSQL_HOST_PORT` | `3307` | Host port mapped to MySQL `3306` |

## Setup & Running in Development Mode

The application provides zero-config `${VAR:default}` fallbacks for local development (`PORT=8090`).

1. Copy the development environment template:
   - **macOS / Linux:**
     ```bash
     cp deployment/dev/.env.example deployment/dev/.env
     ```
   - **Windows (PowerShell):**
     ```powershell
     Copy-Item deployment/dev/.env.example deployment/dev/.env
     ```
2. Update `deployment/dev/.env` with your local MySQL credentials.
3. Open the project in your IDE and run `SocialMediaAPIApplication`, loading `deployment/dev/.env` in your Run Configuration environment variables.
4. Verify the service is healthy:
   - Health check: `http://localhost:8090/api/v1/sma/actuator/health` → expect `{"status":"UP"}`
   - Swagger UI: `http://localhost:8090/api/v1/sma/swagger-ui/index.html`

## Setup & Running in Production Mode (Docker)

1. Navigate to the production deployment folder and create `.env`:
   ```bash
   cd deployment/prod
   cp .env.example .env
   ```
2. Configure `deployment/prod/.env` before starting:
   - Set `PORT=8091` and `IMAGE_TAG=latest`.
   - Set `ALLOWED_ORIGINS` to your production frontend origin(s) (comma-separated, no spaces).
   - Set `SPRING_OPENAPI_ENABLED=false`.
   - Set `MYSQL_HOST`, `MYSQL_DATABASE`, `MYSQL_USER`, `MYSQL_PASSWORD`, and `MYSQL_ROOT_PASSWORD`.
   - Set `UID` and `GID` to match the host user (`id -u` / `id -g`) so the non-root `read_only: true` container runs cleanly.
3. Pull and start the containers:
   ```bash
   docker compose pull
   docker compose up -d
   ```
4. Verify status and logs:
   ```bash
   docker compose ps
   docker compose logs -f social-media-api
   ```
   - Health check: `http://localhost:8091/api/v1/sma/actuator/health` → expect `{"status":"UP"}`
5. Day-2 operations:
   ```bash
   # Stop services
   docker compose down

   # Update to the latest image
   docker compose pull && docker compose up -d
   ```

## Access API Endpoints Easily

- **Dev Swagger UI:** `http://localhost:8090/api/v1/sma/swagger-ui/index.html`

---

## Code Quality

[![Quality Gate Status](https://sonarcloud.io/api/project_badges/quality_gate?project=Elleined_social-media-api)](https://sonarcloud.io/summary/overall?id=Elleined_social-media-api)
[![Reliability Rating](https://sonarcloud.io/api/project_badges/measure?project=Elleined_social-media-api&metric=reliability_rating)](https://sonarcloud.io/summary/overall?id=Elleined_social-media-api)
[![Maintainability Rating](https://sonarcloud.io/api/project_badges/measure?project=Elleined_social-media-api&metric=sqale_rating)](https://sonarcloud.io/summary/overall?id=Elleined_social-media-api)
[![Security Rating](https://sonarcloud.io/api/project_badges/measure?project=Elleined_social-media-api&metric=security_rating)](https://sonarcloud.io/summary/overall?id=Elleined_social-media-api)
