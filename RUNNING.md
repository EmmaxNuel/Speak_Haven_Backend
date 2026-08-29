# Running SpeakHaven (Backend + Frontend)

SpeakHaven is split into **two** repositories (not a monorepo). You need both
running to use the app — the frontend calls the backend REST API (`/api/*`) and
attaches the JWT automatically after login.

| Repo | Folder (local) | Tech |
|------|----------------|------|
| `speakhaven-backend` | `Speak_Haven_Backend` (this repo) | Spring Boot (Java 17), Spring Security + JWT, Spring Data JPA, H2/PostgreSQL |
| `speakhaven-frontend` | `Speak_Haven_Frontend` (sibling repo) | React 19 + Vite (TypeScript), Tailwind CSS v4, React Router |

Clone both **as siblings** in the same directory, then follow the steps below.

---

## 1. Start the backend

```bash
cd Speak_Haven_Backend

# default (file-based H2 — data survives restarts)
./mvnw spring-boot:run

# or, if JAVA_HOME points at a JRE instead of a JDK:
#   JAVA_HOME=/path/to/jdk-17 ./mvnw spring-boot:run

# PostgreSQL profile (optional):
#   POSTGRES_PASSWORD=yourpassword ./mvnw spring-boot:run --spring.profiles.active=postgres
```

- Listens on `http://localhost:8080`.
- A default **admin** account is seeded on first start:
  - email: `admin@speakhaven.local`
  - password: `admin123`
  - (Override these in `application-secrets.properties` for production.)
- H2 console: `http://localhost:8080/h2-console` (JDBC URL
  `jdbc:h2:file:./data/speakhaven`, user `sa`, blank password).

**Secrets:** real SMTP / Paystack / Flutterwave keys go in
`application-secrets.properties` (gitignored). Start from
`application-secrets.example.properties`. With mail/payment keys absent, emails are
logged to the console and online payments won't be testable — the rest of the app
still works.

---

## 2. Start the frontend

```bash
cd Speak_Haven_Frontend
npm install
npm run dev
```

- Serves at `http://localhost:5173`.
- Replace the backend target in `.env` if your backend runs elsewhere:
  ```
  VITE_API_URL=http://localhost:8080/api
  ```

---

## 3. Open the app

Visit **http://localhost:5173**.

### How to log in (by role)

The login screen has a **"Staff / Parent" vs "Student"** toggle.

| Role | Identifier field | Endpoint body |
|------|------------------|---------------|
| Admin | UUID `id` | `{ id, password }` |
| Teacher | UUID `id` | `{ id, password }` |
| Parent | UUID `id` | `{ id, password }` |
| Student | registration number (e.g. `SPK20260001`) | `{ registrationNumber, password }` |

The initial **Admin** (from the seeder) logs in with the `User ID` field using its
UUID and password (`admin123`). Use the Admin dashboard to create Teacher, Parent and
Student accounts — each student gets an auto-generated registration number, and new
accounts' credentials (including that number) are emailed/logged.

Notes:
- **Admin, Teacher, Parent** — enter the raw **UUID** id.
- **Student** — switch to the "Student" tab and enter the **registration number**
  (e.g. `SPK20260001`); no UUID needed.
- Parents linked to multiple children pick one child after login and can switch from
  the top bar; a single child is selected automatically.

---

## Common commands

```bash
# Backend
./mvnw test          # run the test suite
./mvnw clean package # full build (produces target/speakhaven-*.jar)

# Frontend
npm run build        # type-check (tsc) + production build
npm run lint         # oxlint
npm run preview      # serve the built app
```

---

## Related

- Backend: [`speakhaven-backend`](https://github.com/EmmaxNuel/Speak_Haven_Backend)
- Frontend: [`speakhaven-frontend`](https://github.com/EmmaxNuel/Speak_Haven_Frontend)
