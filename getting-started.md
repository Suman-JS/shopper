# Getting Started

This guide walks through setting up Shopper on a new machine after cloning the repository.

## 1. Install prerequisites

Install:

- JDK 25
- Git
- Docker Engine with the Docker Compose plugin
- GNU Make (recommended)

Confirm Java is version 25:

```bash
java -version
```

Confirm Docker Compose is available:

```bash
docker compose version
```

The project includes Maven Wrapper scripts, so a separate Maven installation is not required.

## 2. Clone the repository

Replace `<repository-url>` with the actual Git remote URL:

```bash
git clone <repository-url>
cd shopper
```

If you have already cloned the project, enter its directory:

```bash
cd shopper
```

## 3. Create your local environment file

Copy the example environment file:

```bash
cp .env.example .env
```

Open `.env` and set local passwords:

```dotenv
POSTGRES_USERNAME=local_development
POSTGRES_PASSWORD=choose_a_strong_local_password
POSTGRES_DATABASE=shopper_db
POSTGRES_PORT=22120

DRAGONFLY_HOST=localhost
DRAGONFLY_PASSWORD=choose_another_strong_local_password
DRAGONFLY_PORT=6788
```

Use values appropriate for your local machine. Do not commit `.env` or share its contents. The file is excluded by `.gitignore`.

## 4. Set up the repository Git hooks

Run the project setup target once after cloning:

```bash
make setup
```

This command:

- Confirms you are running it inside the cloned Git repository.
- Makes `.githooks/pre-commit` and `.githooks/pre-push` executable.
- Sets the local Git configuration `core.hooksPath` to `.githooks`.
- Verifies that Git is using the expected hook directory.

The setup command is safe to run again if needed. Verify it with:

```bash
git config --get core.hooksPath
```

It should print `.githooks`.

Once enabled, the hooks run automatically:

- Before each commit, `pre-commit` runs `make format-check`.
- Before each push, `pre-push` runs `make test`.

You can still run either check manually at any time.

## 5. Start Docker

Start Docker Engine/Desktop and verify that the daemon is running:

```bash
docker info
```

The `make dev` target starts the Compose services before launching Spring Boot. The application runs on your host and connects through the mapped host ports:

- PostgreSQL: `localhost:${POSTGRES_PORT}` (default `22120`).
- DragonflyDB: `localhost:${DRAGONFLY_PORT}` (default `6788`).

If you start the application without `make dev`, start the infrastructure manually first:

```bash
docker compose up -d
```

To stop the services:

```bash
docker compose down
```

Do not use `docker compose down -v` unless you intentionally want to delete the named database and cache volumes.

## 6. Build and run the application

The recommended development command is:

```bash
make dev
```

This runs the application with the `dev` Spring profile. The first run may take longer because Maven needs to download dependencies and Docker may need to pull the service images.

The application listens on port `8080` by default.

To stop the application, press `Ctrl+C`. The Docker services remain running; stop them separately with `docker compose down` when needed.

## 7. Verify the application

When startup completes, check the application output for a successful Spring Boot startup.

Springdoc is enabled in the `dev` profile:

- Swagger UI: http://localhost:8080/swagger-ui.html
- OpenAPI JSON: http://localhost:8080/v3/api-docs

The `/health-check` endpoint is protected by HTTP Basic authentication and reports dependency connectivity and runtime metrics. Swagger documentation may not list business API operations until additional controllers are added.

## 8. Run quality checks and tests

The test profile uses an in-memory H2 database. You do not need to start PostgreSQL or DragonflyDB to execute the automated test suite. Docker is only needed when running the application with the `dev` profile.

Run the tests:

```bash
make test
```

Apply formatting:

```bash
make format
```

Check formatting:

```bash
make format-check
```

Build and verify the project:

```bash
make build
```

The current automated tests are application-context and configuration smoke tests. As business services and API endpoints are added, add focused unit tests and integration tests for their behavior. Keep tests independent and deterministic; use the test profile and its in-memory H2 database for ordinary application tests.

## 9. Useful Make targets

| Command             | What it does                                                |
| ------------------- | ----------------------------------------------------------- |
| `make setup`        | Enables the repository's Git hooks; run once after cloning. |
| `make dev`          | Starts the app using the `dev` profile.                     |
| `make test`         | Runs tests using the `test` profile.                        |
| `make format`       | Applies Spotless formatting.                                |
| `make format-check` | Checks formatting.                                          |
| `make build`        | Runs `clean verify`.                                        |
| `make prod`         | Packages the JAR without tests.                             |
| `make start`        | Packages and starts the JAR with the `prod` profile.        |
| `make clean`        | Removes generated Maven output.                             |

You can also invoke Maven directly using `./mvnw`.

## Troubleshooting

### Docker daemon is unavailable

Start Docker and verify it with:

```bash
docker info
```

### Port is already in use

The default host ports are `22120` for PostgreSQL and `6788` for DragonflyDB. Change `POSTGRES_PORT` or `DRAGONFLY_PORT` in `.env` if either port is already in use.

### Missing environment variables

Confirm that `.env` exists in the repository root and contains the PostgreSQL and DragonflyDB variables shown in `.env.example`. Spring Boot imports this file through `spring.config.import`; Docker Compose also reads it for variable substitution.

### Database connection fails

Check service health and logs:

```bash
docker compose ps
docker compose logs postgres
```

### DragonflyDB connection fails

Check the container and logs:

```bash
docker compose ps
docker compose logs dragonfly
```

Ensure `DRAGONFLY_PASSWORD` in `.env` matches the password supplied to the application.

### Formatting hook fails

Run the formatter, inspect the changes, and retry the commit:

```bash
make format
git diff
git add .
git commit
```
