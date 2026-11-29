
.PHONY: setup format format-check build dev test prod start clean

# Run once after cloning to enable the repository-managed Git hooks.
setup:
	@set -eu; \
	if ! git rev-parse --is-inside-work-tree >/dev/null 2>&1; then \
		echo "Error: run 'make setup' from inside the cloned Git repository." >&2; \
		exit 1; \
	fi; \
	chmod +x .githooks/pre-commit .githooks/pre-push; \
	git config --local core.hooksPath .githooks; \
	if [ "$$(git config --local --get core.hooksPath)" != ".githooks" ]; then \
		echo "Error: failed to configure Git hooks." >&2; \
		exit 1; \
	fi; \
	echo "Git hooks configured successfully."; \
	echo "  pre-commit: make format-check"; \
	echo "  pre-push:   make test"

format:
	./mvnw spotless:apply

format-check:
	./mvnw spotless:check

dev:
	docker compose up -d
	./mvnw spring-boot:run -Dspring-boot.run.profiles=dev

test:
	./mvnw test -Dspring.profiles.active=test

build:
	./mvnw clean verify

prod:
	./mvnw clean package -DskipTests

start: prod
	java -jar target/shopper-0.0.1-SNAPSHOT.jar --spring.profiles.active=prod

clean:
	./mvnw clean
