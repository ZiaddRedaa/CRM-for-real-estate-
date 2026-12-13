# Client Service

## Run locally

Use Java 17 and an existing SQL Server database. The default connection uses the local Auth SQL Server login and targets `ClientDB` on `localhost:1433`. The login needs access to `ClientDB`. Override the defaults with `CLIENT_DB_URL`, `CLIENT_DB_USERNAME`, or `CLIENT_DB_PASSWORD` as needed. Run `./mvnw.cmd spring-boot:run` on Windows. The service listens on port `8083` by default.

- In standalone mode, `AUTH_BASE_URL` and `DEAL_BASE_URL` default to `http://localhost:8086` and `http://localhost:8085`. Client validates tokens through Auth's `/api/users/me` and reads deal stages through `/deals`.
- Set the same `CLIENT_LOOKUP_TOKEN` in Client, Deal, and Interaction for the internal existence check. `HEAD /internal/clients/{id}` returns `204` for an existing client and `404` for a missing one. The shared token is sent in `X-Client-Lookup-Token`.
- Docker Compose registers Client as `client-service` and sets `CLIENT_DISCOVERY_ENABLED=true`, so Client resolves Auth and Deal through Eureka. Set `EUREKA_ENABLED=false` when running Client standalone without a registry.

## Postman

Use a Bearer token from Auth.

| Method and path | Role | Response |
| --- | --- | --- |
| `POST /api/clients` | Agent | `201` with the new client ID |
| `GET /api/clients` | Admin or Manager | `200` with the client list and deal statuses |
| `GET /api/clients/{id}` | Admin or Manager | `200` with the client's details and deal status, or `404` |

Example request for `POST http://localhost:8083/api/clients`:

```json
{
  "name": "Ahmed Ali",
  "phone": "01012345678",
  "propertyType": "APARTMENT",
  "minBudget": 1500000,
  "maxBudget": 2200000,
  "address": "Nasr City, Cairo"
}
```

`propertyType` accepts one of `APARTMENT`, `VILLA`, or `SHOP`. Budgets must be nonnegative and the minimum must be at most the maximum.

`dealStatus` reflects the latest deal by ID. A client without a deal is `NOT_STARTED`. The ongoing deal stages map to `IN_PROGRESS`, `CLOSED` maps to `SUCCEEDED`, and `LOST` maps to `FAILED`. A failed Deal Service request returns `503` when reading clients with deal statuses.
