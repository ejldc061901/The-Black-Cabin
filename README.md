# The Black Cabin - Booking

Server-rendered booking site for a single cabin in Tanay, Philippines. Guests check availability,
get a live quote, and pay through PayMongo or Stripe. The host manages pricing, blocked dates,
photos, and iCal sync from a protected admin dashboard.

## Stack

- Java 21, Spring Boot 3.5 (MVC, Data JPA, Security, Validation, Mail)
- Thymeleaf + Tailwind CSS (compiled to a static file)
- PostgreSQL (Supabase) with Flyway migrations; H2 for local development
- PayMongo and Stripe Checkout, with a local fake gateway
- Supabase Storage for photos (local disk in development)

The original React/Vite SPA is kept in `legacy-react/` for reference and is not deployed.

## Run locally

Prerequisites: JDK 21 and Node.js. Maven is bundled via the wrapper.

```powershell
# Point to your JDK if Java is not on PATH
$env:JAVA_HOME = 'C:\Users\DelaCruzE\.jdks\jdk-21.0.13.1+2'

# Build the stylesheet once (or use: npm run watch:css)
npm install
npm run build:css

# Start the app (H2 in-memory, fake payments, demo data)
.\mvnw.cmd spring-boot:run
```

Open http://localhost:8080. Admin login is at http://localhost:8080/login with
`admin` / `local-dev-only` in the local profile.

## Run with PostgreSQL

```powershell
docker compose up --build
```

This starts Postgres 16 and the app with the `docker` profile. Flyway creates the schema and seeds
settings; demo data is enabled. The app is at http://localhost:8080.

## Production

Deploy with `render.yaml` (Docker, free plan) or any container host. Required environment variables:

| Variable | Purpose |
| --- | --- |
| `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` | Supabase Postgres (use the pooler URL) |
| `ADMIN_USERNAME`, `ADMIN_PASSWORD` | Admin account, created on first start |
| `APP_BASE_URL` | Public origin, used for payment redirect URLs |
| `PAYMONGO_SECRET_KEY`, `PAYMONGO_WEBHOOK_SECRET` | PayMongo Checkout |
| `STRIPE_SECRET_KEY`, `STRIPE_WEBHOOK_SECRET` | Stripe Checkout |
| `SUPABASE_URL`, `SUPABASE_SERVICE_KEY`, `SUPABASE_BUCKET` | Photo storage |
| `MAIL_HOST`, `MAIL_PORT`, `MAIL_USERNAME`, `MAIL_PASSWORD`, `MAIL_FROM` | Gmail SMTP |
| `HOLIDAY_DATES`, `HOLIDAY_SURCHARGE_PCT` | Comma-separated ISO dates and surcharge |
| `ICAL_FEEDS` | Comma-separated iCal URLs to import |

Webhook endpoints:

- PayMongo: `POST /api/webhooks/paymongo`
- Stripe: `POST /api/webhooks/stripe`

Both verify the provider signature and are idempotent by event id.

## How booking works

1. `GET /book` renders dates, guests, payment methods, and a server-side quote.
2. `POST /book` validates input, prices the stay, and creates a `PENDING` booking holding the dates
   for 15 minutes. It returns a redirect to the provider's checkout.
3. The provider redirects back to `/success/{ref}`. The page polls the status endpoint until the
   webhook confirms payment.
4. The webhook verifies the signature, records the event id, and confirms the booking inside a
   transaction. Confirmed bookings are protected from overlap by a Postgres exclusion constraint.
5. Stale holds expire on a schedule. Confirmation emails are sent asynchronously after commit.

## Security

- Strict Content-Security-Policy, CSRF protection (webhooks exempt), secure session cookies in prod.
- BCrypt password hashing (strength 12) and role-based access to `/admin/**`.
- Bean Validation on all forms; output escaped with `th:text`.
- Image uploads validated by MIME type, magic bytes, and a 5 MB limit.
- Per-IP rate limiting on booking, login, and checkout POSTs.
- No PII or secrets in logs; all secrets come from the environment.

## Project layout

```
src/main/java/com/blackcabin/   domain, repository, service, web, config, security
src/main/resources/templates/   Thymeleaf pages and fragments
src/main/resources/static/      CSS (input + compiled), JS, images, fonts
src/main/resources/db/migration Flyway SQL
legacy-react/                   original React app (reference only)
```

## Tests

```powershell
.\mvnw.cmd test
```
