# Interaction Service

Independent Spring Boot/Maven service. This is only the Interaction service folder; the reference repository is used only as a layout example.

## Run

Requires Java 17+, Maven, SQL Server, Eureka, and services registered as `client-service` and `property-service`.
The local URL defaults to the `SQLEXPRESS` instance; override `DB_URL` for another instance or deployment. Set `DB_USERNAME` and `DB_PASSWORD` to your SQL Server login locally (do not commit credentials), plus `SERVER_PORT` and `EUREKA_URL`, then run `mvn spring-boot:run`. SQL Server Browser must be running for named-instance discovery.

## API

- `POST /api/interactions` records a call, visit, or message after validating the client.
- `GET /api/clients/{id}/interactions` returns that client's interactions, newest first.
- `POST /api/appointments` creates a future appointment and validates client/property IDs. Viewing appointments require `propertyId`.
- `GET /api/appointments/upcoming` returns scheduled appointments in time order.

An agent cannot have two scheduled appointments at the same instant; the service checks this before saving.

## Integration contract to align with the team

- Client lookup uses `HEAD /internal/clients/{id}` (404 means missing). Set the same `CLIENT_LOOKUP_TOKEN` in Interaction and Client.
- Property lookup: `GET /api/properties/{id}` (404 means missing).

Confirm the property path and service name with the Property owner before merging.

Authentication and role checks are expected at the API Gateway/Auth integration layer.
