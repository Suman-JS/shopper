# Shopper

Shopper is a Java 25 and Spring Boot application built with Maven. The current repository is an application starter: it includes the Spring Boot entry point and infrastructure/configuration for PostgreSQL, DragonflyDB (Redis-compatible), database migrations with Flyway, Spring Data JPA, Spring Security, request validation, and OpenAPI documentation.

> **Project status:** The checked-in application currently contains the bootstrap class and a context-load test. No business modules, API endpoints, or Flyway migration scripts are present yet. The test suite currently contains application-context and configuration smoke tests.

## Technology stack

| Area                 | Technology                              |
| -------------------- | --------------------------------------- |
| Language             | Java 25                                 |
| Framework            | Spring Boot 4.1.3                       |
| Build                | Maven Wrapper                           |
| Persistence          | Spring Data JPA, PostgreSQL             |
| Cache / Redis API    | DragonflyDB                             |
| Database migrations  | Flyway                                  |
| Security             | Spring Security                         |
| Validation           | Jakarta Bean Validation via Spring Boot |
| API documentation    | Springdoc OpenAPI                       |
| Code formatting      | Spotless with Google Java Format        |
| Local infrastructure | Docker Compose                          |

## Prerequisites

Install the following before starting:

- **JDK 25** (the project targets Java 25).
- **Docker Engine** and the Docker Compose plugin.
- **Git**.
- `make` (optional, but recommended; the repository's common developer commands are exposed through the Makefile).

You do not need to install Maven globally. Use the checked-in Maven Wrapper (`./mvnw`).

Verify the tools:

```bash
java -version
docker --version
docker compose version
git --version
make --version
```

## Getting started

For the complete first-time setup—including cloning, environment configuration, starting dependencies, installing Git hooks, and running the application—follow **[Getting Started](getting-started.md)**.

The short version is:

```bash
git clone <repository-url>
cd shopper
cp .env.example .env
# Edit .env and set strong local passwords.
make setup
make dev
```

The `make dev` target starts the services declared in `compose.yaml` and then launches Spring Boot. Spring Boot imports the root `.env` file for local development. Ensure Docker is running before starting the application.

## Common commands

Run these commands from the repository root:

| Command             | Description                                                             |
| ------------------- | ----------------------------------------------------------------------- |
| `make setup`        | Configure and enable the repository Git hooks (run once after cloning). |
| `make dev`          | Run the application with the `dev` Spring profile.                      |
| `make test`         | Run tests with the `test` Spring profile.                               |
| `make build`        | Run `clean verify` (including tests).                                   |
| `make format`       | Apply Spotless formatting.                                              |
| `make format-check` | Check formatting without modifying files.                               |
| `make prod`         | Create the packaged JAR without running tests.                          |
| `make start`        | Package the application and run the JAR with the `prod` profile.        |
| `make clean`        | Remove Maven build output.                                              |

Equivalent Maven Wrapper commands can be used if `make` is unavailable:

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
./mvnw test -Dspring.profiles.active=test
./mvnw clean verify
./mvnw spotless:apply
./mvnw spotless:check
```

## Local infrastructure

`compose.yaml` currently defines:

| Service     | Container port | Host port | Purpose                     |
| ----------- | -------------: | --------: | --------------------------- |
| PostgreSQL  |         `5432` |   `22120` | Primary relational database |
| DragonflyDB |         `6379` |    `6788` | Redis-compatible data store |

Both services use named Docker volumes so their data survives container restarts.

When the application runs on your host machine (the default `make dev` workflow), it connects through `localhost:${POSTGRES_PORT}` and `localhost:${DRAGONFLY_PORT}`. Inside Docker, use the Compose service names and container ports instead.

## Configuration

Local credentials and database settings are read from the root `.env` file by both Docker Compose and Spring Boot. Spring Boot imports it using `spring.config.import`. Create it from the committed template:

```bash
cp .env.example .env
```

Update the values before running the project:

```dotenv
POSTGRES_USERNAME=local_development
POSTGRES_PASSWORD=replace_with_a_strong_local_password
POSTGRES_DATABASE=shopper_db
POSTGRES_PORT=22120

DRAGONFLY_HOST=localhost
DRAGONFLY_PASSWORD=replace_with_a_strong_local_password
DRAGONFLY_PORT=6788
```

Do not commit `.env`, production credentials, or other secrets. `.env` is ignored by Git; `.env.example` should contain safe placeholders only.

Spring profiles currently provided:

- `dev` — used by `make dev`; Docker Compose is started by the Makefile, and DevTools restart plus Springdoc API documentation are enabled.
- `test` — uses an in-memory H2 database and disables Springdoc UI/API docs.
- `prod` — disables DevTools. Provide PostgreSQL and DragonflyDB externally through environment variables when running the packaged application.

The shared `application.properties` contains the datasource, DragonflyDB connection, and local `.env` import settings. Redis-backed cache configuration is implemented in `com.sumanjs.shopper.config.cache.CacheConfig`. The `test` profile uses an in-memory H2 database and does not start PostgreSQL or DragonflyDB. This keeps the test suite isolated from local development data and allows `make test` to run without Docker.

## Redis-backed caching

Caching is enabled through `com.sumanjs.shopper.config.cache.CacheConfig` and uses DragonflyDB. The `users` cache has a 5-minute TTL, `user-permissions` has a 2-minute TTL, and other cache names use the 5-minute default. See [caching documentation](docs/caching.md) for `@Cacheable` and `@CacheEvict` usage.

The `/health-check` endpoint reports PostgreSQL and DragonflyDB connectivity, JVM metrics, uptime, and HikariCP pool metrics. It remains protected by the application's existing authentication policy because it exposes operational details.

## API documentation

Springdoc is enabled in the `dev` and `prod` profiles. Once the application is running, the standard endpoints are:

- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`

These endpoints expose API documentation for controllers that are added to the application.

## Git hooks and code quality

The repository includes:

- `.githooks/pre-commit` — runs `make format-check` before each commit.
- `.githooks/pre-push` — runs `make test` before each push.

Git does not automatically use the `.githooks` directory. After cloning, run this once:

```bash
make setup
```

This target makes the hook scripts executable and configures the local repository with `core.hooksPath=.githooks`. It is safe to run more than once. You can verify the configuration with `git config --get core.hooksPath`.

To run the checks manually:

```bash
make format-check
make test
```

If formatting fails, apply the formatter and review the resulting changes:

```bash
make format
```

## Docker image

A multi-stage `Dockerfile` is included. Build the image from the repository root:

```bash
docker build -t shopper:local .
```

Run the image only after providing the required database and DragonflyDB connection settings. The current Dockerfile packages the application but does not bundle PostgreSQL or DragonflyDB; use Compose or another deployment environment to provide those services.

## Repository layout

```text
shopper/
├── .githooks/                 # Pre-commit and pre-push checks
├── .mvn/                      # Maven Wrapper configuration
├── src/
│   ├── main/
│   │   ├── java/com/sumanjs/shopper/
│   │   │   └── ShopperApplication.java
│   │   └── resources/
│   │       ├── application.yml
│   │       ├── application-dev.yaml
│   │       ├── application-prod.yml
│   │       ├── application-test.yml
│   │       └── db/migration/  # Flyway migration location
│   └── test/
├── .env.example               # Local environment template
├── compose.yaml               # PostgreSQL and DragonflyDB
├── Dockerfile
├── Makefile
├── getting-started.md
├── mvnw
└── pom.xml
```

## Contributing

1. Create a branch for your change.
2. Keep code formatted with Spotless.
3. Add or update tests for behavior changes.
4. Run `make format-check`, `make test`, and `make build` as appropriate.
5. Do not commit credentials, `.env`, build output, or IDE-specific files.

## License

No license file is currently present in this repository. Add a `LICENSE` file before distributing the project under an open-source license.
