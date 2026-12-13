# CRM

## Run with Docker

Start Docker Desktop with Linux containers. Copy `.env.example` to `.env` and set `MSSQL_SA_PASSWORD`, `CRM_DB_PASSWORD`, and `CLIENT_LOOKUP_TOKEN`. Use distinct values. Set `AUTH_BOOTSTRAP_ADMIN_ENABLED=true` and fill in the four admin fields to create the first admin in a new database.

```powershell
docker compose up -d --build --wait --wait-timeout 420
docker compose ps
```

Compose starts SQL Server, Eureka, the gateway, and the five backend services. The gateway starts after the backends accept HTTP requests and register as UP in Eureka. SQL Server databases and JWT keys persist in Docker volumes. The container databases are separate from any SQL Server already installed on the host. Use `docker compose down` to stop the stack and keep its data.

## Service discovery

Open the Eureka dashboard at `http://localhost:8761` unless you changed `EUREKA_PORT`. The six application registrations are `AUTH`, `CLIENT-SERVICE`, `PROPERTY-SERVICE`, `DEAL-SERVICE`, `INTERACTION-SERVICE`, and `API-GATEWAY`. Their status should be `UP` once registration finishes.

The gateway routes requests by the service names registered in Eureka. Client uses the same registry to reach Auth and Deal. Deal and Interaction use it to reach Client and Property.

## Frontend API

The bundled React frontend sends requests to `/api`. Vite forwards them to the gateway using `GATEWAY_PORT` from the repository's `.env` file and defaults to port `8080`. For Postman, send requests directly to `http://localhost:<GATEWAY_PORT>/api`. Send the returned access token as `Authorization: Bearer <accessToken>` on authenticated requests.

| Route relative to the API base | Backend |
| --- | --- |
| `/auth/login`, `/admin/users`, `/users/me` | Auth |
| `/clients`, `/clients/{id}` | Client |
| `/properties` and its subpaths | Property |
| `/deals` and its subpaths | Deal |
| `/interactions`, `/clients/{id}/interactions`, `/appointments`, `/appointments/upcoming` | Interaction |

The gateway accepts browser requests from localhost and 127.0.0.1 development origins. Set `FRONTEND_ORIGINS` to a comma-separated list for other origins. The health endpoint is `http://localhost:8080/actuator/health`.

## Method logs

The shared Spring AOP module lives in `backend/src/log`. Docker writes one file per Java service in the repository's `logs/` directory. Auth writes `logs/auth.log`, Interaction writes `logs/interaction-service.log`, the Gateway writes route results to `logs/api-gateway.log`, and Eureka records registrations in `logs/eureka-server.log`.

The aspect records the method name, outcome, and elapsed time for calls that pass through Spring proxies. It covers controllers, services, application components, and repositories. Private methods, static methods, and calls made by a bean to its own methods bypass the proxy. Log entries contain method metadata only.

For a standalone build, install the shared module from the repository root with `.\backend\src\auth\mvnw.cmd -f backend\pom.xml -pl src/log -am install`. Individual services can set `CRM_LOG_DIR` to change their log directory.
Press `Ctrl+C` to exit the live log stream. To stop the containers while keeping database data and logs, run:

```powershell
cd frontend
npm.cmd ci
npm.cmd run dev
```


