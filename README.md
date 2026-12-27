# FoodFlow

FoodFlow is a food ordering platform with three portals:

- **Customers** browse restaurants, build a cart, check out, pay, track orders and download invoices.
- **Restaurant owners** register, set up their restaurant, manage menus and food items, and move orders through their status lifecycle.
- **Admins** approve, activate and deactivate restaurants, and manage food categories.

The backend is a Spring Boot REST API backed by MySQL stored procedures. The frontend is a React single-page app.

## Tech stack

| Layer | Technologies |
| --- | --- |
| Backend | Java 21, Spring Boot 4.1.1 (Spring MVC, Spring JDBC), MySQL Connector/J, jBCrypt, springdoc-openapi 3.1.1, JUnit 5 / Mockito |
| Frontend | React 19, TypeScript 6, Vite 8, React Router 7, Axios, styled-components, react-hot-toast, oxlint |
| Infrastructure | Docker, GitHub Actions, Render (backend), Netlify (frontend), Railway (MySQL, optional profile) |

## Repository structure

```
FoodFlow/
├── .github/workflows/foodflow-cicd.yml   CI/CD pipeline
├── food-ordering-backend/                Spring Boot API
│   ├── Dockerfile
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/foodordering/food_ordering_backend/
│       │   ├── controller/   REST endpoints
│       │   ├── service/      Service interfaces and impl/ business rules
│       │   ├── repo/         Store interfaces, impl/ (calls stored procedures), mapper/
│       │   ├── dtos/         request/ and response/ objects
│       │   ├── model/        Domain entities
│       │   ├── security/     Bearer token interceptor
│       │   ├── config/       CORS, OpenAPI, startup logging
│       │   └── exception/    Exceptions and GlobalExceptionHandler
│       └── resources/        application.properties, application-local/railway.properties
└── food-ordering-frontend/               React + Vite app
    ├── public/_redirects                 SPA fallback for Netlify
    └── src/
        ├── api/                          Axios client and one module per resource
        ├── components/                   Shared and feature components
        ├── context/                      Auth and app state
        ├── pages/                        customer/, restaurant/, admin/, auth/
        ├── routes/AppRoutes.tsx          Route table and role guards
        └── types/                        API types
```

## Prerequisites

- JDK 21
- MySQL 8 (or a compatible server)
- Node.js 22 and npm
- Docker (optional, for building the backend image)

## Database setup

**The repository does not include the MySQL schema or the stored procedures.** The backend calls about 90 `sp_*` procedures (for example `sp_orders_create`, `sp_users_get_by_email`, `sp_restaurant_dashboard_get_summary`) and will not run until a database provides them.

Your database needs:

- Tables and procedures for users, roles, sessions, restaurants, menus, menu categories, food items, food categories, carts, addresses, orders, order items, payments, invoices and restaurant dashboard data.
- Reference data for roles: `CUSTOMER`, `RESTAURANT_OWNER`, `ADMIN`.
- Reference data for order statuses: `PLACED`, `ACCEPTED`, `REJECTED`, `PREPARING`, `READY`, `OUT_FOR_DELIVERY`, `DELIVERED`, `CANCELLED`.

## Configuration

### Backend

The app does not start without a profile, because the datasource is only defined in the profile files.

| Profile | Where it is set | Variables |
| --- | --- | --- |
| `local` | `src/main/resources/application-local.properties` (git-ignored, create it yourself) | `spring.datasource.url`, `spring.datasource.username`, `spring.datasource.password`. The default URL is `jdbc:mysql://localhost:3306/food_ordering_system`. |
| `railway` | `application-railway.properties` (reads environment variables) | `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` |

Settings in `application.properties` that apply to every profile:

| Variable | Default | Purpose |
| --- | --- | --- |
| `PORT` | `9090` | HTTP port |
| `CORS_ALLOWED_ORIGINS` | `http://localhost:5173` | Comma-separated list of allowed frontend origins |

### Frontend

Create `food-ordering-frontend/.env` (git-ignored):

| Variable | Default | Purpose |
| --- | --- | --- |
| `VITE_API_BASE_URL` | `http://localhost:9090` | Backend base URL |

## Running locally

**1. Start the backend**

```bash
cd food-ordering-backend
chmod +x mvnw            # first time only
./mvnw spring-boot:run -Dspring-boot.run.profiles=local
```

The API runs at `http://localhost:9090`. Swagger UI is at `http://localhost:9090/swagger-ui.html`.

**2. Start the frontend**

```bash
cd food-ordering-frontend
npm ci
npm run dev
```

The app runs at `http://localhost:5173`.

## Testing and building

| Task | Command |
| --- | --- |
| Backend tests (JUnit 5) | `cd food-ordering-backend && ./mvnw clean verify` |
| Backend Docker image | `cd food-ordering-backend && docker build -t foodflow-backend .` |
| Frontend lint | `cd food-ordering-frontend && npm run lint` |
| Frontend production build | `cd food-ordering-frontend && npm run build` |

Backend tests cover the restaurant, menu and menu category controllers and services (92 test methods). The frontend has lint and build checks but no automated tests.

## Business rules

**Restaurant approval.** A restaurant must be approved by an admin before it can be activated. Approval moves `PENDING` to `APPROVED`. Activation and deactivation only apply to `APPROVED` restaurants.

**Order lifecycle.** Orders move through these statuses:

| From | Allowed next statuses |
| --- | --- |
| `PLACED` | `ACCEPTED`, `REJECTED`, `CANCELLED` |
| `ACCEPTED` | `PREPARING`, `CANCELLED` |
| `PREPARING` | `READY`, `CANCELLED` |
| `READY` | `OUT_FOR_DELIVERY` |
| `OUT_FOR_DELIVERY` | `DELIVERED` |

- Restaurant owners can accept, reject, advance and cancel orders.
- Customers can cancel an order only while it is `PLACED`.
- Any other transition is rejected with `INVALID_STATUS_TRANSITION`.

**Pricing.** Tax is 5% of the subtotal, rounded half-up to two decimals. The total is the subtotal plus tax.

**Payments.**

- Payment methods are `UPI`, `CARD` and `COD`.
- Payment is only accepted for a `PLACED` order, and each order can be paid once.
- `UPI` and `CARD` are recorded as successful immediately. An invoice is created on success.
- `COD` is recorded as `PENDING`.

## Deployment

The GitHub Actions workflow (`.github/workflows/foodflow-cicd.yml`) runs on pushes and pull requests to `main`:

1. **Backend tests**: `./mvnw clean verify`, then a Docker build.
2. **Frontend build**: `npm ci`, `npm run lint`, `npm run build`.
3. **Backend deploy** (pushes to `main` only, after both jobs pass): calls a Render deploy hook. The hook URL is stored in the `RENDER_DEPLOY_HOOK` secret, in the `production` environment.

Deployment settings:

- **Backend:** provide the `railway` profile's variables (`DB_URL`, `DB_USERNAME`, `DB_PASSWORD`), set `SPRING_PROFILES_ACTIVE=railway` and set `CORS_ALLOWED_ORIGINS` to your frontend URL. The app reads `PORT` from the environment.
- **Frontend (Netlify):** set `VITE_API_BASE_URL` to your backend URL at build time. `public/_redirects` sends all routes to `index.html`.

## Known limitations

- **Payments are simulated.** UPI and card payments are marked successful without contacting a payment provider.
- **The database schema is not in the repository** (see [Database setup](#database-setup)).
- **The frontend has no automated tests.** Only lint and build run in CI.
- **Auth tokens are stored in `localStorage`.**
