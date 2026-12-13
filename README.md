# CRM

## Run with Docker

Start Docker Desktop with Linux containers. Copy `.env.example` to `.env` and set `MSSQL_SA_PASSWORD`, `CRM_DB_PASSWORD`, and `CLIENT_LOOKUP_TOKEN`. Use distinct values. Set `AUTH_BOOTSTRAP_ADMIN_ENABLED=true` and fill in the four admin fields to create the first admin in a new database.

```powershell
docker compose up -d --build
docker compose ps
```

Compose starts SQL Server, Eureka, the gateway, and the four backend services. SQL Server databases and JWT keys persist in Docker volumes. The container databases are separate from any SQL Server already installed on the host. Use `docker compose down` to stop the stack and keep its data.

## Service discovery

Open the Eureka dashboard at `http://localhost:8761` unless you changed `EUREKA_PORT`. The five application registrations are `AUTH`, `CLIENT-SERVICE`, `PROPERTY-SERVICE`, `DEAL-SERVICE`, and `API-GATEWAY`. Their status should be `UP` once registration finishes.

The gateway routes requests by the service names registered in Eureka. Client uses the same registry to reach Auth and Deal. Deal uses it to reach Client and Property.

## Frontend API

Set the frontend base URL to `http://localhost:8080/api` unless you changed `GATEWAY_PORT`. For example, send `POST /auth/login` relative to that base URL. Send the returned access token as `Authorization: Bearer <accessToken>` on authenticated requests.

| Route relative to the API base | Backend |
| --- | --- |
| `/auth/login`, `/admin/users`, `/users/me` | Auth |
| `/clients`, `/clients/{id}` | Client |
| `/properties` and its subpaths | Property |
| `/deals` and its subpaths | Deal |

The gateway accepts browser requests from localhost and 127.0.0.1 development origins. Set `FRONTEND_ORIGINS` to a comma-separated list for other origins. The health endpoint is `http://localhost:8080/actuator/health`.
