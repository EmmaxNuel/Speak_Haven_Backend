# SpeakHaven (Backend)

A school communication and record-management platform with role-based access for
Administrators, Teachers, Parents and Students. SpeakHaven handles class groups,
attendance, grade sheets, report cards, announcements, group messaging, timetables,
fee records and online payments.

> **Repository layout:** this is the **backend** repository (`speakhaven-backend`).
> The frontend lives in a separate repository (`speakhaven-frontend`) — the two are
> halves of the same application.

## Tech stack

- Java 17 + Spring Boot 4
- Spring Data JPA / Hibernate (JPA `SINGLE_TABLE` inheritance with a `role` discriminator)
- Spring Security with JWT authentication (`@PreAuthorize` role checks)
- Layered architecture: `entity/` → `repository/` → `service/` → `controller/`, with `dto/` and `config/`
- Database: H2 (file-based, for local dev) or PostgreSQL (`postgres` profile)
- Email: Spring Boot mail (Gmail SMTP / transactional provider via `application-secrets.properties`)
- Payments: Paystack + Flutterwave via a provider-agnostic `PaymentProvider` interface

## Actors & permissions

| Role | Capabilities |
|------|-------------|
| ADMIN | Class groups, teacher/parent/student accounts, linking parents to students, announcements, attendance, fee records, manual payments |
| TEACHER | Group messages, attendance, assignments/grades, report cards, timetables |
| PARENT / STUDENT | Timetable, feedback, report card, attendance, assignments, announcements, messages, fee payment via Paystack/Flutterwave |

Parents can be linked to multiple children — the API exposes the list of accessible
students (`GET /api/portal/students`), and every student-scoped endpoint is
authorization-checked server-side so a parent can only read their own children's data.

### Login — one shared endpoint, one credential shape

**Every** role signs in with a human-friendly **login id** + password instead of a raw
UUID. All four roles hit the same `POST /api/auth/login`:

```json
{ "loginId": "ADM0001", "password": "..." }
```

| Role | Login id format | Example |
|------|-----------------|---------|
| ADMIN | `ADM` + zero-padded sequence | `ADM0001` |
| TEACHER | `TCH` + zero-padded sequence | `TCH0001` |
| PARENT | `PAR` + zero-padded sequence | `PAR0001` |
| STUDENT | `SPK` + year + zero-padded sequence | `SPK20260001` |

The login id prefix decides which role repository resolves it; the resolved account
(and the issued JWT, the subject, foreign keys and authorization checks) uses the real
User UUID regardless of the login path. A unique login id is generated automatically
when `AdminService` creates each account (and for the seeded admin in `DataSeeder`).
The id is purely a login/display convenience — the UUID remains the internal key.

## Running locally

Prerequisites: **JDK 17** (a full JDK — the project targets Java 17, and a
JRE alone won't build it), Maven (or use the included `./mvnw` wrapper).

```bash
# default: file-based H2 (data survives restarts)
./mvnw spring-boot:run
```

If Maven picks up a JRE without `javac`, point it at the JDK explicitly:

```bash
JAVA_HOME=/path/to/jdk-17 ./mvnw spring-boot:run
```

For PostgreSQL:

```bash
POSTGRES_PASSWORD=yourpassword ./mvnw spring-boot:run --spring.profiles.active=postgres
```

A default admin account is seeded on first start (see `application.properties` /
`application-secrets.properties` — override the password in production).

**Secrets:** real SMTP / Paystack / Flutterwave credentials go in
`application-secrets.properties`, which is gitignored. Copy
`application-secrets.example.properties` as a starting point.

## API

The full API (login, admin, teacher, parent/student portal, payments, webhooks) is
documented in `SpeakHaven-API-Testing-Guide.docx`. All endpoints live under `/api/`
and require a Bearer token except `POST /api/auth/login` and the payment webhooks.

The API enables CORS for the local frontend origins (see
`app.cors.allowed-origins` in `application.properties` / `CorsConfig.java`), so
the React app can call it directly from `http://localhost:5173`.

## Related

- Frontend: [`speakhaven-frontend`](https://github.com/EmmaxNuel/Speak_Haven_Frontend) (separate repository)