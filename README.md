# Klyn

Klyn is a Brazilian personal-finance PWA (pt-BR, BRL) for tracking manual accounts and monthly cash flow. This repository contains the first end-to-end vertical slice: local dev sign-in, one personal space, one manual BRL account, one expense, and a monthly dashboard.

## Stack

- `web/`: React + TypeScript + Vite PWA
- `api/`: Java 21 + Spring Boot modular monolith (identity, ledger, analytics, shared)
- PostgreSQL + Flyway migrations
- Docker Compose for local runtime

## Prerequisites

- Docker Desktop / Docker Engine with Compose
- Node.js 20+ and npm (for local web development)
- Java 21 (project includes Maven wrapper). The slice was built and tested with Java 21.0.9; the local machine also had newer JDKs installed, so `JAVA_HOME` was pointed at 21.

## Run locally

```bash
docker compose up --build
```

Services:
- Web: http://localhost:5173
- API: http://localhost:8080
- Swagger UI: http://localhost:8080/swagger-ui
- OpenAPI JSON: http://localhost:8080/v3/api-docs

The web container proxies `/api` to the API container. For local Vite dev, run the API on port 8080 and use `npm run dev` in `web/`. If the API runs on another local port, start Vite with `KLYN_API_URL=http://127.0.0.1:<port>`.

## Environment variables

See `.env.example`.

- `DB_URL` (default `jdbc:postgresql://localhost:5432/klyn`)
- `DB_USER` / `DB_PASSWORD` (default `klyn` / `klyn`)
- `CORS_ALLOWED_ORIGINS` (default `http://localhost:5173,http://127.0.0.1:5173`)
- `DEV_AUTH_ENABLED` (default `true`) enables the local dev identity route; set `false` to disable it
- `POSTGRES_PORT` (default `5432`) host port for Docker Compose Postgres
- `KLYN_API_URL` (default `http://127.0.0.1:8080`) Vite dev proxy target
- `E2E_BASE_URL` (default `http://127.0.0.1:5173`) Playwright base URL

## Development identity and OIDC seam

Sign-in uses a local development identity endpoint (`POST /api/dev/login`) that creates a server-side HTTP session for a seeded dev person. Identity resolution is server-side (`GET /api/me`, session cookie); the client never supplies user/household IDs, and any supplied ids are ignored/server-derived.

The seam is explicit: `DevAuthController`/`IdentityService` establish the authenticated principal, and all ledger/analytics queries resolve the household from the authenticated user. A real OIDC provider can replace the dev login adapter while keeping domain code unchanged. Real OIDC wiring and credentials are intentionally deferred.

## Domain notes (slice)

- All financial records are scoped to the authenticated user's personal household.
- Money is `NUMERIC(19,4)`/`BigDecimal` server-side; JSON amounts are decimal strings.
- Financial dates are local calendar dates in `America/Sao_Paulo`; dashboard month is `YYYY-MM` (defaults to current Sao Paulo month).
- Transactions in this slice: `INCOME` and `EXPENSE` only. Uncategorized shows as `Sem categoria`.
- Seeded categories are system defaults (Moradia, Alimentação, Transporte, Saúde, Lazer, Contas e serviços, Compras, Renda). No demo transactions are seeded.
- The PWA service worker caches only the static app shell; `/api/**` responses are never cached and financial screens show an offline state when the API is unreachable.

## Migrations

Flyway runs automatically on API startup (and in tests against PostgreSQL). Versioned SQL lives in `api/src/main/resources/db/migration/`:

- `V1__init.sql`: users, households, household_members, accounts, categories, transactions
- `V2__seed_categories.sql`: system Brazilian default categories

## Tests

API (runs Flyway and SQL against PostgreSQL; set `TEST_DB_URL` if not using the default):

```bash
docker compose up -d postgres
cd api
TEST_DB_URL=jdbc:postgresql://localhost:5432/klyn TEST_DB_USER=klyn TEST_DB_PASSWORD=klyn ./mvnw test
```

If Compose uses a non-default host port, override the test URL, for example `TEST_DB_URL=jdbc:postgresql://localhost:55432/klyn ./mvnw test`.

Web:

```bash
cd web
npm ci
npm run lint
npm run test
npm run build
```

End-to-end (API + web running):

```bash
cd web
npx playwright install chromium
npm run e2e
```

## Evidence capture

Screenshots at 360, 768, and 1440 widths are committed under [`docs/evidence/`](docs/evidence/README.md) with the exact capture commands and links to each state (empty space, add expense, populated dashboard, empty month).

## OpenAPI

The contract is generated from the running API at `/v3/api-docs`. The committed copy is [`docs/api/openapi.json`](docs/api/openapi.json).
