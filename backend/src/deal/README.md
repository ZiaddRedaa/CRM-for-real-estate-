# Deal Service

Independent Spring Boot/Maven service. This is only the Deal service folder; the reference repository is used only as a layout example.

## Run

Requires Java 17+, Maven, SQL Server, Eureka, and registered services named `client-service` and `property-service`.
The local URL defaults to the `SQLEXPRESS` instance; override `DB_URL` for another instance or deployment. Set `DB_USERNAME` and `DB_PASSWORD` to your SQL Server login locally (do not commit credentials), plus `SERVER_PORT` and `EUREKA_URL`, then run `mvn spring-boot:run`. SQL Server Browser must be running for named-instance discovery.

## API

- `POST /api/deals` creates an Inquiry deal after checking the client and Available property.
- `GET /api/deals` lists deals; optional `clientId` and `agentId` filters are supported.
- `PUT /api/deals/{id}/stage` changes a deal stage. Moving to Negotiation reserves the property; Closed marks it Sold and requires `agreedPrice`; Lost releases a Reserved property.

Stage transitions follow Inquiry → Viewing → Negotiation → Contract → Closed; Lost is allowed from any active stage. Property updates happen over HTTP and are not part of the local database transaction.

## Integration contract to align with the team

- Client lookup uses `HEAD /internal/clients/{id}` (404 means missing). Set the same `CLIENT_LOOKUP_TOKEN` in Deal and Client.
- Property lookup: `GET /api/properties/{id}` returns JSON containing `status` (`AVAILABLE`, `RESERVED`, or `SOLD`).
- Property status update: `PATCH /api/properties/{id}/status` with `{"status":"RESERVED|SOLD|AVAILABLE"}`.

Confirm these paths and status names with the Client and Property owners before merging.

Authentication and role checks are expected at the API Gateway/Auth integration layer.
