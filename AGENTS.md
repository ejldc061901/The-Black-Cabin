# AGENTS.md

Guidance for coding agents working in this repository.

## What this is

A server-rendered booking site for a single cabin: Spring Boot 3.5 + Thymeleaf + Tailwind + JPA.
The original React/Vite SPA is preserved in `legacy-react/` for reference only; do not extend it.

## Commands (Windows PowerShell)

```powershell
# Java is not on PATH. Use the portable JDK:
$env:JAVA_HOME = 'C:\Users\DelaCruzE\.jdks\jdk-21.0.13.1+2'

# Tests (must pass before finishing work)
.\mvnw.cmd test

# Run locally (H2, fake payments, admin/local-dev-only)
.\mvnw.cmd spring-boot:run

# Rebuild Tailwind after changing templates or CSS
npm install
npm run build:css

# Run with Postgres + Flyway (requires Docker)
docker compose up --build
```

Local URL: http://localhost:8080. Admin: http://localhost:8080/login (`admin` / `local-dev-only`).

## Architecture

- `src/main/java/com/blackcabin/domain` - entities, enums, value objects.
- `.../repository` - Spring Data JPA interfaces.
- `.../service` - business logic. `BookingService` (create/confirm/cancel/expire), `WebhookService`
  (signature verification + idempotency), `PricingService` (sums `PricingRule`s), availability and iCal.
- `.../service/payment` - `PaymentGateway` adapters: PayMongo, Stripe, Fake (local only), plus router and
  HMAC helpers. Add providers by implementing `PaymentGateway`, not by branching in controllers.
- `.../service/storage` - `FileStorageService` with local and Supabase implementations.
- `.../web` - MVC controllers, REST endpoints, DTOs, `FormatUtils`.
- `.../config` - `AppProperties`, `SecurityConfig` (CSP/CSRF/RBAC), `WebConfig`, `DataSeeder`.
- `src/main/resources/templates` - Thymeleaf. Shared chrome in `fragments/layout.html`.
- `src/main/resources/static` - `css/input.css` (source), `css/app.css` (generated, committed), JS, images, fonts.
- `src/main/resources/db/migration` - Flyway SQL (Postgres). `V2` adds a GiST exclusion constraint that
  blocks overlapping `CONFIRMED` bookings.

## Conventions and invariants

- Java 21, constructor injection, no field injection. Keep classes focused (SOLID).
- No comments unless they explain a non-obvious reason.
- Do not log PII (email, phone, names) or secrets. Log booking references only.
- Validate all user input with Bean Validation; templates must use `th:text` (never `th:utext`).
- CSRF stays enabled; only `/api/webhooks/**` is exempt. Admin routes require `ROLE_ADMIN`.
- Secrets come from environment variables only; never commit them.
- Keep the CSP in `SecurityConfig` strict (`'self'`, no inline script/style). Self-host fonts and CSS.
- After editing templates or `input.css`, run `npm run build:css` and commit the regenerated `app.css`.
- Booking availability is enforced in a transaction (settings row lock) plus the Postgres exclusion
  constraint. Do not remove either layer.

## Environment variables (production)

`DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `ADMIN_USERNAME`, `ADMIN_PASSWORD`, `APP_BASE_URL`,
`PAYMONGO_SECRET_KEY`, `PAYMONGO_WEBHOOK_SECRET`, `STRIPE_SECRET_KEY`, `STRIPE_WEBHOOK_SECRET`,
`SUPABASE_URL`, `SUPABASE_SERVICE_KEY`, `SUPABASE_BUCKET`, `MAIL_HOST`, `MAIL_PORT`, `MAIL_USERNAME`,
`MAIL_PASSWORD`, `MAIL_FROM`, `HOLIDAY_DATES`, `HOLIDAY_SURCHARGE_PCT`, `ICAL_FEEDS`.
