# PostgreSQL connection (Operion)

## Where the settings live

| What | Location |
|------|----------|
| Spring Boot JDBC URL, user, schema, JPA | `src/main/resources/application.properties` |
| Local password override (optional) | `application-local.properties` in the **project root** (copy from `application-local.properties.example`) |
| Docker Postgres (user, DB name, port) | `docker-compose.yml` |
| `operion` schema creation | `docker/postgres/init/01-schema.sql` |

Environment variables override properties (good for CI and run configs):

- `SPRING_DATASOURCE_URL` — default `jdbc:postgresql://localhost:5432/operion_local_db`
- `SPRING_DATASOURCE_USERNAME` — default `postgres`
- `SPRING_DATASOURCE_PASSWORD` — default `postgres` (matches Docker below)

Hibernate uses schema **`operion`** (`spring.jpa.properties.hibernate.default_schema=operion`). Tables are created/updated on startup (`spring.jpa.hibernate.ddl-auto=update`).

## Connection details (local Docker)

After `docker compose up -d`:

| Field | Value |
|-------|--------|
| Host | `localhost` |
| Port | `5432` |
| Database | `operion_local_db` (matches IntelliJ data source) |
| User | `postgres` |
| Password | `postgres` (see `docker-compose.yml`) |
| Schema | `operion` |

JDBC URL: `jdbc:postgresql://localhost:5432/operion_db`

## Start Postgres

From the project root:

```bash
docker compose up -d
```

Check health: `docker compose ps`

## IntelliJ / DataGrip

1. **View → Tool Windows → Database**
2. **+ → Data Source → PostgreSQL**
3. Use the table above; on the **Schemas** tab, enable **`operion`**
4. **Test Connection** → **OK**

Use the same values if you connect with **pgAdmin**, **DBeaver**, or `psql`:

```bash
psql -h localhost -p 5432 -U postgres -d operion_db
```

## Run the app

With Docker Postgres running, defaults in `application.properties` should work (`password=postgres`).

If your Postgres uses a different password, either:

- Create `application-local.properties` from the example file, or
- Set `SPRING_DATASOURCE_PASSWORD` in your IDE run configuration / shell.

Then:

```bash
./gradlew bootRun
```

On Windows: `gradlew.bat bootRun`

## Existing Postgres (no Docker)

1. Create database: `CREATE DATABASE operion_db;`
2. Connect to `operion_db` and run: `CREATE SCHEMA IF NOT EXISTS operion;`
3. Point `spring.datasource.*` (or env vars) at your host, port, user, and password.
