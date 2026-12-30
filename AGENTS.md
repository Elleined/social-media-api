# AGENTS.md

Operational guide for AI coding agents working on `social-media-api`.

## Stack & Commands

- **Java:** 25 (Eclipse Temurin toolchain)
- **Spring Boot:** 4.2.0
- **Build tool:** Gradle Wrapper 9.9.4 (Groovy DSL)
- **Build & verify:**
  - Windows: `.\gradlew.bat clean build --no-daemon`
  - macOS/Linux: `./gradlew clean build --no-daemon`
- **Static analysis:** Error Prone (`2.54.0`) + NullAway (`0.14.4`, `JSpecifyMode=true`, scoped to `com.elleined.socialmediaapi`, currently `CheckSeverity.WARN` while existing Lombok `@NoArgsConstructor` entities/DTOs and MapStruct mappers are migrated; disabled on test compilation).
- **Important:** Do not use withdrawn Java 21 preview string templates (`STR."..."`); use standard concatenation or `.formatted(...)`.

## Architecture & Conventions

- Base package: `com.elleined.socialmediaapi`
- Main packages: `config`, `controller`, `dto`, `exception`, `jwt`, `mapper`, `model`, `populator`, `repository`, `request`, `scheduler`, `service`, `validator`, `ws`.
- Context path: `/api/v1/sma`
- `CORSConfig` lives in `com.elleined.socialmediaapi` and reads comma-separated `allowed-origins` and `allowed-methods` (no spaces) as `List<String>` via `@Value`, passing `.toArray(String[]::new)`; keep `ALLOWED_METHODS` aligned with the HTTP methods actually exposed by controllers (`GET`, `POST`, `PUT`, `PATCH`, `DELETE`).
- Use `${VAR:default}` fallbacks in `src/main/resources/application.properties` so IDE dev runs work zero-config.
- Use MapStruct (`1.6.3`) for entity/DTO mapping alongside Lombok (`1.18.48`) with `lombok-mapstruct-binding`.

## Critical Invariants & Security

- Never commit `.env` or `mysql.env` files or hardcode secrets/tokens. Only `.env.example` templates belong in Git.
- Keep `ALLOWED_ORIGINS` comma-separated with **no spaces** (SpEL `split(',')` does not trim whitespace).
- Stateless JWT auth is configured in `SecurityConfiguration`; only `/login/**` and `/register/**` are explicitly permitted without authentication (check actuator/Swagger rules before exposing them in secured environments).
- Production Docker Compose runs non-root (`UID:GID`), `read_only: true`, `cap_drop: [ALL]`, and `no-new-privileges:true`.

## Testing & Skills

- Test properties live in `src/test/resources/application.properties` (explicit overrides only, no empty `VAR=` placeholders).
- Project AI skills are installed under `.agents/skills/`:
  - `java-springboot`
  - `spring-boot-testing`
  - `java-junit`
  - `springboot-security`
  - `spring-boot-openapi-documentation`
