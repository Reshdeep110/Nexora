# NEXORA · Inventory and order management

NEXORA connects a single organisation’s product catalogue, stock ledger and customer orders. Staff can explain a stock change from its movement record. Customers can order the available items, see the price used at checkout and cancel eligible orders. Dashboards read the same PostgreSQL data.

[Delivery evidence and limitations](HANDOVER.md) · [Desktop overview](docs/admin.png) · [Mobile account](docs/phone.png) · [Sign in](docs/login.png)

![Administrator overview using disposable integration test records](docs/admin.png)

## First run

Start in the extracted NEXORA directory. Use Python 3 for the optional credential generator. On Windows use `py` if needed. The generator creates a private local .env and refuses to overwrite it. Alternatively copy .env.example to .env and supply independent random DB_PASSWORD, JWT_SECRET (at least 32 bytes) and APP_BOOTSTRAP_ADMIN_PASSWORD (12–72 ASCII characters). Choose a private administrator email before the first start.

### Docker Compose v2

```sh
python scripts/init_env.py
docker compose config --quiet
docker compose up -d --build
docker compose ps
curl -f http://localhost:8080/api/v1/health
```

Open http://localhost:5173 after all services are healthy. The root Compose file binds to loopback, uses the postgres service internally and keeps data in nexora_data. Stop with `docker compose down`. Keep the volume. The older backend-only Compose project has a separate database volume.

### Native development

Use JDK 21, Maven 3.9.9, PostgreSQL 16 and Node 24 with npm. Generate .env once as above. Start only PostgreSQL with the first command below or provision a local database named nexora owned by the configured DB_USERNAME with the password from .env. Use Bash with the locally generated file.

```bash
docker compose up -d postgres
set -a
. ./.env
set +a
cd nexora
mvn spring-boot:run
```

For PowerShell, from the root with PostgreSQL running, load the generated plain key-value file and start the API.

```powershell
Get-Content .env | ForEach-Object {
  $key, $value = $_ -split '=', 2
  Set-Item -Path "Env:$key" -Value $value
}
Set-Location nexora
mvn spring-boot:run
```

In another terminal from the root run the following.

```sh
cd nexora-frontend
npm ci
npm run dev
```

Use APP_BOOTSTRAP_ADMIN_EMAIL and APP_BOOTSTRAP_ADMIN_PASSWORD to sign in. Store the generated login privately, clear the bootstrap password in the environment and restart the backend. Bootstrap runs only for an absent email and will not reset an existing account. Never commit .env. PostgreSQL initial credentials apply to a fresh volume only.

**Configuration.** DB_URL defaults to jdbc:postgresql://localhost:5432/nexora. JWT_EXPIRATION_MS defaults to 3600000. APP_CORS_ALLOWED_ORIGINS must include the exact browser origin. For native Vite use nexora-frontend/.env.local for VITE_API_BASE_URL and VITE_CURRENCY only. Defaults are http://localhost:8080/api/v1 and INR. Currency selects formatting only. Compose supplies these public values at build time.

## Demonstration workflow

1. As admin create a category, a product with a unique SKU and an opening stock adjustment with a reason. Check movement history.
2. Create an inventory manager under Staff access. Use a separate browser session to register a customer with an unused email.
3. Place an order from Products. Inspect the order total and reduced stock. Cancel while confirmed and check the compensating movement.
4. Place another order. As staff advance it through processing, shipping and delivery. Check Reports for the placement date in UTC. Delivered order value excludes cancellations and does not measure cash received.

## Architecture and source map

```mermaid
flowchart TD
  U[Browser] --> R[React and TypeScript]
  R --> A[Axios and TanStack Query]
  A --> S[Spring Security JWT]
  S --> C[Validated REST controllers]
  C --> T[Transactional services]
  T --> J[Spring Data JPA]
  J --> D[(PostgreSQL)]
  F[Flyway migrations] --> D
```

- nexora/src/main/java/com/nexora contains the Spring Boot 3.4.5 API, DTOs, security, services, persistence and exception mapping. The existing Maven directory is retained. JPA validates the schema.
- nexora/src/main/resources/db/migration holds immutable V1 and additive V2. V2 indexes customer orders, order lines, product filtering and movement history. Before upgrading, back up the database and resolve any rows returned by `SELECT lower(trim(name)), count(*) FROM categories GROUP BY 1 HAVING count(*) > 1`. The new unique index rejects those collisions.
- nexora-frontend/src contains lazy-loaded React pages, shared components, role-aware navigation, typed api/client.ts and api/services.ts. TanStack Query manages server state. Product input uses React Hook Form and Zod. Tailwind, shadcn/ui utilities, Lucide, Recharts and date-fns support the interface.
- nexora/postman holds the collection and environment. qa holds live browser and concurrency checks. docs contains screenshots of generated test records.

```mermaid
erDiagram
  APP_USERS ||--o| CUSTOMERS : "optional login"
  CATEGORIES ||--o{ PRODUCTS : groups
  PRODUCTS ||--|| INVENTORY : tracks
  PRODUCTS ||--o{ STOCK_MOVEMENTS : records
  APP_USERS o|--o{ STOCK_MOVEMENTS : performs
  CUSTOMERS ||--o{ CUSTOMER_ORDERS : places
  CUSTOMER_ORDERS ||--|{ ORDER_ITEMS : contains
  PRODUCTS ||--o{ ORDER_ITEMS : references
```

Customers created by staff may have no login. Registration creates a linked profile. Role is an enum on the user. The service combines duplicate lines, locks stock in product ID order, checks availability and snapshots database unit prices using BigDecimal. Orders begin CONFIRMED. A transaction commits stock deductions, movements, lines and totals together. Order locking serializes status updates and cancellation. An owner or admin can cancel pending or confirmed orders once. Staff progress confirmed orders to PROCESSING, SHIPPED and DELIVERED. A database check also blocks negative inventory.

## API and permissions

Base URL **http://localhost:8080/api/v1**. See [OpenAPI snapshot](docs/openapi.json), live http://localhost:8080/swagger-ui.html and http://localhost:8080/v3/api-docs. Staff means ADMIN or INVENTORY_MANAGER. The web client uses the operations below except product PATCH (available through Postman) and health (deployment probe).

| Path | Method and access |
|---|---|
| /auth/register, /auth/login | POST public. Registration creates CUSTOMER |
| /users/me | GET authenticated identity |
| /health | GET public |
| /products | GET active catalogue public, inactive staff. POST staff |
| /products/{id} | GET active public, inactive restricted. PUT and PATCH staff. DELETE admin for deactivation |
| /categories | GET authenticated. POST staff |
| /categories/{id} | PUT staff |
| /inventory | GET staff, supports search |
| /inventory/{productId} | GET authenticated |
| /inventory/adjustments | POST staff with productId, quantityDelta and reason |
| /inventory/{productId}/movements | GET staff, latest 100 |
| /customers | GET and POST staff |
| /customers/{id} | GET and PUT staff |
| /customers/me | GET and PUT customer |
| /customers/{id}/orders | GET staff or owner |
| /orders | GET staff or own, optional status filter. POST customer |
| /orders/{id} | GET staff or owner |
| /orders/{id}/cancellation | POST admin or owner |
| /orders/{id}/status | PATCH staff with status |
| /reports/inventory | GET staff |
| /reports/summary | GET admin |
| /reports/orders | GET admin or customer’s own data. Optional from and to as inclusive UTC dates |
| /admin/users | GET and POST admin for staff management |

Use zero-based page, size and sort for paged lists. Try GET /products?search=dock&active=true&page=0&size=20&sort=name,asc or filter by categoryId. POST /orders accepts an items array of productId and quantity pairs. Never send prices. Standard responses carry success, message, data and timestamp. Null fields may be absent. A successful deactivation returns 204 without a body. Handle 400 for validation, 401 for authentication, 403 for access denial, 404 for missing resources, 409 for conflicts and 500 for unexpected errors. Security filters can return a shorter error envelope.

### Authentication and API testing

Log in with email and password. Use data.accessToken as a bearer credential in Swagger Authorize or an Authorization header. A BCrypt hash stays on the server. The client stores the JWT in sessionStorage and clears it on logout or 401. A 403 indicates denied access. There is no refresh or immediate server revocation. Any script running in the origin could read session storage, so restrict third-party scripts and enforce a reviewed content security policy before publication.

Import both JSON files under nexora/postman. Select NEXORA local, keep baseUrl at http://localhost:8080 and enter adminEmail and adminPassword as private local values. Run the collection in order on disposable data. Scripts generate unique account details and capture role tokens and resource IDs. Clear local values afterwards. Do not share the populated environment.

## Verification and builds

Use a disposable PostgreSQL database and loaded environment as for native startup. The opt-in flag enables the database suite. The local package build includes tests. From the root in Bash run each command independently.

```bash
(cd nexora && NEXORA_TEST_DATABASE=true mvn test)
(cd nexora && NEXORA_TEST_DATABASE=true mvn package)
(cd nexora-frontend && npm ci && npm test && npm run build)
java -jar nexora/target/nexora-api-1.0.0.jar
```

For live checks start the API and Vite first. Export the test administrator credentials as APP_BOOTSTRAP_ADMIN_EMAIL and APP_BOOTSTRAP_ADMIN_PASSWORD in the test shell. Use a disposable Linux test environment with Chromium. These tests create persistent records. The browser runner uses a sandbox-disabled test browser for the isolated local application only.

```bash
python -m pip install playwright
python qa/concurrency.py
CHROMIUM=/usr/bin/chromium python qa/browser.py
```

Browser captures are written to /tmp. To reproduce the order race use a fresh installation or ensure the test product can be created. See the delivery report for observed results.

## Deployment and next steps

Build the web dist directory with the intended public API URL. Serve with an SPA fallback as in nexora-frontend/default.conf. Run the JAR with private runtime secrets and a dedicated PostgreSQL account. Configure the exact HTTPS origin and a TLS reverse proxy. Keep database access private, restrict Swagger and add login throttling at the gateway. Test restore and migrations against a staging backup, monitor health and logs, and verify all roles before directing traffic. Rotate any old credentials. Local Compose is a development configuration.

The application covers a single organisation. Add tenant isolation before hosting unrelated businesses. Contact-to-login linking needs an identity verification workflow. There is no payment reconciliation, password recovery, CSV export or notification service. Priorities for further work include audit retention, session revocation, expanded browser coverage and sustained load tests. See HANDOVER.md for release limits.
