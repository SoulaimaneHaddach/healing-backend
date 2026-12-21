# Healing Backend

Spring Boot backend for the Healing app. It handles doctors, bookings, an admin panel API, push notifications (Firebase) and real-time updates (WebSocket).

## Tech stack

- Java 25, Spring Boot 3.5, Maven
- MySQL with Spring Data JPA and Flyway
- Spring Security with JWT
- Caffeine cache locally, Redis in production
- Swagger / OpenAPI docs

## Run locally

1. Start MySQL on `localhost:3306` and create a database named `healing` (user `root`, no password, as with XAMPP).
2. Start the app:

   ```bash
   ./mvnw spring-boot:run
   ```

The app runs on `http://localhost:8080` with the `local` profile. Swagger UI is at `http://localhost:8080/swagger-ui.html`.

## Main endpoints

| Path | What it does |
|---|---|
| `POST /api/auth/login` | Doctor login, returns a JWT |
| `GET /api/doctors`, `/api/doctors/{id}` | Public list of doctors and doctor details |
| `GET/PUT /api/doctors/me` | Logged-in doctor's profile |
| `POST /api/doctors/{id}/bookings` | Book an appointment (public) |
| `GET /api/doctors/{id}/bookings`, `PUT /api/bookings/{id}/status` | Manage bookings (login needed) |
| `POST /devices/register` | Register a device for push notifications |
| `/api/admin/**` | Admin API (`POST /api/admin/login`, then admin role needed) |
| `/ws` | WebSocket (STOMP) endpoint |
| `/actuator/health` | Health check |

Send the JWT as `Authorization: Bearer <token>`.

## Production

Set `SPRING_PROFILES_ACTIVE=prod` and provide these environment variables:

- `DATABASE_URL`, `DATABASE_USERNAME`, `DATABASE_PASSWORD`
- `JWT_SECRET`
- `REDIS_HOST`, `REDIS_PORT`, `REDIS_PASSWORD` (optional: `REDIS_USERNAME`, `REDIS_SSL`)
- Google credentials for Firebase push notifications (Application Default Credentials)

Build and run with Docker:

```bash
docker build -t healing-backend .
docker run -p 8080:8080 --env-file .env healing-backend
```

Every push to `main` builds the app and triggers a deploy to Render (see [.github/workflows/render-deploy.yml](.github/workflows/render-deploy.yml) and [render.yaml](render.yaml)).
