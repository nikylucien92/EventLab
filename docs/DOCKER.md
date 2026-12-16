# EventLab — Docker Setup

## Prerequisites

- Git
- Docker Engine with Docker Compose v2 (Linux), or Docker Desktop (Windows)
- Available host ports: 3307, 8081 and 8082

Java, Maven and a local MySQL installation are not required for the containerized backend. On Linux, prefix Docker commands with `sudo` if your user does not have access to the Docker daemon.

## Architecture

Docker Compose builds and runs three services on a shared network:

| Service | Internal address | Host address |
| --- | --- | --- |
| MySQL 8 | `mysql:3306` | `127.0.0.1:3307` |
| Event Service | `event-service:8081` | `127.0.0.1:8081` |
| Booking Service | `booking-service:8082` | `127.0.0.1:8082` |

Event Service uses `event_db`; Booking Service uses `booking_db` and communicates with Event Service through REST at `http://event-service:8081`.

Both services use multi-stage Dockerfiles: Maven builds the application with Java 21, and a Java 21 runtime executes the packaged JAR.

The MySQL healthcheck verifies database connectivity before the Spring Boot services start. Booking Service also waits for the Event Service container to start; this does not guarantee that its HTTP API is ready yet.

## Configuration

Run the following commands from the repository root.

Linux / Git Bash:

```bash
cp .env.example .env
```

Windows PowerShell:

```powershell
Copy-Item .env.example .env
```

If `.env` already exists, keep it rather than overwriting it.

Edit `.env` and replace the example passwords.

| Variable | Purpose |
| --- | --- |
| `MYSQL_ROOT_PASSWORD` | MySQL administrator password |
| `MYSQL_USER` | Application database user; keep `eventlab` to match `init.sql` |
| `MYSQL_PASSWORD` | Application database password |
| `ADMIN_USERNAME` | HTTP Basic operator username |
| `ADMIN_PASSWORD` | HTTP Basic operator password |

The root `.env` is ignored by Git. Never commit actual credentials. Compose passes the required variables to each container; separate service-level `.env` files are not needed for this setup.

## Start the backend

```bash
docker compose up --build -d
docker compose ps
```

Wait until MySQL is `healthy` and both application containers are running. Check the Spring Boot startup logs:

```bash
docker compose logs -f event-service booking-service
```

Press Ctrl+C to exit the log viewer without stopping the containers.

## Verify the APIs

Open these URLs in a browser or use Postman:

- `http://localhost:8081/api/events`
- `http://localhost:8082/api/bookings/event/1/count`

Both should return HTTP 200. On a fresh database, the expected bodies are `[]` and `0` respectively.

On Linux, the equivalent commands are:

```bash
curl -i http://localhost:8081/api/events
curl -i http://localhost:8082/api/bookings/event/1/count
```

To verify inter-service communication, create an event with `POST /api/events` on port 8081 using HTTP Basic operator credentials, then create a booking with `POST /api/bookings` on port 8082 using the returned event ID. Use a future event date and a valid participant name and email.

## Database initialization and persistence

On the first startup with an empty volume, MySQL creates the configured user and runs `database/init.sql`. The script ensures both schemas exist and grants the application user access to the booking schema; MySQL grants access to the event schema through `MYSQL_DATABASE`. Hibernate creates or updates the application tables.

The named volume `mysql_data` stores database files independently of the containers. Initialization scripts and initial MySQL credentials are not reapplied to an existing initialized volume.

An existing native MySQL server or another MySQL container using host port 3306 can remain running. EventLab uses host port 3307 and its own database storage. To inspect its database with DBeaver or MySQL Workbench, connect to `127.0.0.1:3307` using the application credentials from `.env`.

## Lifecycle commands

| Command | Purpose |
| --- | --- |
| `docker compose up -d` | Start the environment |
| `docker compose up --build -d` | Build and start after code changes |
| `docker compose ps` | Inspect container status |
| `docker compose logs -f` | Follow logs |
| `docker compose stop` | Stop containers |
| `docker compose down` | Remove containers and network, preserving database data |
| `docker compose down -v` | Remove containers, network and database volume |

**Warning:** `docker compose down -v` permanently deletes the project's Docker database data. Use it only when intentionally resetting a disposable environment. It does not reset a separate native MySQL installation.

## Troubleshooting

- **Port already in use:** stop conflicting application processes (including IntelliJ runs) or other containers using the required host ports.
- **MySQL unhealthy:** inspect `docker compose logs mysql`. Check credentials, the fixed application username and initialization errors. Changing `.env` does not change existing database passwords.
- **Application startup failure:** inspect `docker compose logs event-service booking-service` and verify the database configuration.
- **Booking returns HTTP 503:** verify Event Service is running and ready. Inspect its logs and the Booking Service logs.
- **Docker permission denied on Linux:** use `sudo docker compose ...` if appropriate for your installation.

## Scope

This setup covers the three backend containers for local development and demonstration. The frontend is not included in this Compose configuration. The shared database user, HTTP Basic authentication and local HTTP endpoints are development choices, not a production deployment configuration.
