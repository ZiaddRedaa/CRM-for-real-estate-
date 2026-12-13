# Interaction Service

Spring Boot service for client contact history and appointments.

## Run

Run `docker compose up -d --build` from the repository root. Compose prepares `interaction_db`, starts Interaction on port `8087` inside the network, and registers it as `INTERACTION-SERVICE` in Eureka.

For a standalone run, use Java 17+ and Maven. Set `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `EUREKA_URL` and `CLIENT_LOOKUP_TOKEN`, then run `mvn spring-boot:run`. The default database URL uses `SQLEXPRESS`.

Install the shared log module as described in the root README before running Maven standalone. For a standalone Docker build, use the repository root as the build context with `docker build -f backend/src/interaction/Dockerfile .`.

## API

Send an active account's Bearer token with requests through the Gateway.

- `POST /api/interactions` records a call, visit, or message after validating the client.
- `GET /api/clients/{id}/interactions` returns that client's interactions, newest first.
- `POST /api/appointments` creates a future appointment and validates client/property IDs. Viewing appointments require `propertyId`.
- `GET /api/appointments/upcoming` returns scheduled appointments in time order.

An agent cannot have two scheduled appointments at the same instant. The service checks this before saving.

## Service calls

- Client lookup uses `HEAD /internal/clients/{id}` (404 means missing). Set the same `CLIENT_LOOKUP_TOKEN` in Interaction and Client.
- Property lookup uses `GET /properties/{id}` (404 means missing).

