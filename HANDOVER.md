# NEXORA engineering handover · 20 December 2026

**Disposition** — Native application verified on a disposable PostgreSQL instance. Suitable for local demonstration. Container execution and production acceptance remain open.

## A. Scope and baseline

I inspected the supplied archive, separate configuration files, Maven dependencies, Java entities, repositories, services, controllers, DTOs, JWT and role rules, schema, test suite, Postman files and the existing partial web client. The standalone Java 25 build metadata diverged from the archive. I used the matching Java 21 and Spring Boot 3.4.5 source pair, retained the original two module paths, kept the first Flyway migration unchanged and extended the existing API. The original uploads remain available separately.

## B. Architecture

The browser uses React, Vite, TypeScript and TanStack Query with typed Axios services. Spring Security checks bearer credentials. Validated DTOs enter Spring controllers and transactional services. JPA writes to PostgreSQL 16 under Flyway schema control. The model uses one role per user, optional linked customer profiles, one stock balance per product and priced order lines. Order and inventory locks protect concurrent mutations. The root README includes component and relationship diagrams.

## C. Module status

| Module | Implemented scope and verification boundary |
|---|---|
| Identity | Registration, login, current account, protected routes, session expiry handling and role restrictions. Invalid login and bad bearer covered. Wall-clock expiry was not timed. |
| Catalogue | Category create/edit, product list/detail, filtering, pagination, validation, PUT editing and administrator deactivation. PATCH covered in API tests. |
| Stock | Search, adjustments with reasons, latest 100 movements and low-stock reporting. Zero units means out of stock, 1–9 means low. Negative adjustments and insufficient stock tested. |
| Customers | Staff directory, contact management, self-service edits and scoped order history. Cross-account denial checked through the API. |
| Orders | Multi-product checkout, backend pricing, status transitions, cancellation and stock restoration. Browser checkout and cancellation passed. Multi-line and fulfilment cases ran through HTTP. |
| Dashboards and reports | Role-specific views, stock and order summaries, date filtering, activity charts and delivered order value. Dashboard visits tested. Chart values were not independently reconciled with an external ledger. |
| Administration | Admin staff creation and directory. Managers can edit categories and fulfil orders. They cannot create staff or cancel orders. Profile settings use the signed-in identity. |

## D. Files to review

| Location | Changes |
|---|---|
| nexora/src/main/java/com/nexora | Business services, repository locking, controller permissions, DTOs, validation and error handling |
| nexora/src/main/resources | Environment configuration and V2__operations.sql indexes and normalized category uniqueness |
| nexora/src/test and nexora/postman | Domain, MockMvc and boundary checks, runnable collection and local variables |
| nexora-frontend/src | App routes, auth, layout, api/client.ts, api/services.ts, components, feature pages, styles and qa.test.tsx |
| nexora-frontend | Locked dependencies, Vite configuration, Dockerfile and Nginx SPA routing |
| Root infrastructure | docker-compose.yml, .env.example, scripts/init_env.py and ignore rules |
| qa and docs | Live Python tests, OpenAPI snapshot, test screenshots and verification excerpts |
| README.md | Setup, API matrix, schema, security, usage, deployment and release considerations |

## E. API integration

The root README enumerates methods, paths and permissions. The API exposes 24 documented paths. The UI uses /api/v1/users/me for identity, /api/v1/admin/users for staff and /api/v1/orders/{id}/cancellation for cancellation. Staff operations use the authenticated backend. Only customers place orders. The OpenAPI snapshot was fetched from the running server. The collection gives executable examples where generic response schemas lack detail.

## F. Verification record

| Verification | Result | Evidence |
|---|---|---|
| Backend compile and package | Passed | NEXORA_TEST_DATABASE=true mvn -o -B package, BUILD SUCCESS with cached dependencies |
| Backend tests | Passed | 8 run, 0 failures, 0 errors, 0 skipped |
| Database | Passed | PostgreSQL 16.12, fresh schema migrated to V2, JAR startup validated schema |
| API and security | Passed | Newman ran 65 requests, 74 assertions, zero failures, including negative cases |
| Concurrency | Passed | Six competing purchases produced one 201 and five 409 responses. Six cancellation attempts produced one 200 and five 409 responses. Final stock 1, three movements |
| Frontend production build | Passed | npm run build, TypeScript and Vite. Rollup removed unsupported annotation comments in Zod |
| Frontend unit and component checks | Passed | npm test, four Vitest cases covering redirect, validation, loading/error/empty states and pagination |
| Browser integration | Passed | Playwright Chromium with live Vite and Spring. Three roles, catalogue creation, inventory adjustment, staff creation, registration, order and cancellation. Desktop 1440 and mobile 390 pixel width checks, no observed page or console errors |
| Frontend runtime dependency audit | Passed for this run | npm audit --omit=dev reported zero known findings. Development and Java dependency risks require separate review |
| Local configuration | Passed | Generated a fresh .env and validated with Compose config --quiet |
| Docker startup | Unverified | No Docker daemon available. Image build, service health and persistent restart were not exercised |

See docs/verification.txt for selected output. Live tests used generated records. Local PostgreSQL ran with isolated trust authentication, so deployment database password enforcement remains unverified.

## G. Run and reproduce

From the extracted root run the first block for Compose. Save the local bootstrap login securely and follow the README for credential removal.

```sh
python scripts/init_env.py
docker compose up -d --build
docker compose ps
```

Alternatively, after generating .env, use a local PostgreSQL 16 instance or start only the postgres service. In Bash use the following from the root.

```bash
docker compose up -d postgres
set -a
. ./.env
set +a
(cd nexora && mvn spring-boot:run)
```

In a second terminal run `cd nexora-frontend && npm ci && npm run dev`. Visit http://localhost:5173. For a test database with the variables loaded, run the following from the root.

```bash
(cd nexora && NEXORA_TEST_DATABASE=true mvn test)
(cd nexora && NEXORA_TEST_DATABASE=true mvn package)
(cd nexora-frontend && npm ci && npm test && npm run build)
python qa/concurrency.py
CHROMIUM=/usr/bin/chromium python qa/browser.py
```

The last two commands require running servers and test admin credentials. Install Python Playwright before the browser check. See the root README for PowerShell and Postman.

## H. Remaining delivery risks

- Staging, production deployment, existing customer database upgrades, restore rehearsals, large-scale performance, additional browsers and external security review remain open.
- No refresh or revocation endpoint, password reset, multi-tenant isolation, payment tracking, notification feed, data export or dedicated product reactivation operation. Staff-created contacts have no self-service account linking.
- Browser coverage samples major paths. Some negative cases are covered at HTTP or component level only. The local concurrency check covers one contested item, not sustained load.
- Resolve category names that collide after trimming and lowercasing before V2. Protect secrets, backups and logs, configure TLS and restrict public documentation before deployment.
