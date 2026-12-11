# 📋 Task Tracker App

This is a **full-stack task tracking application** built with [Quarkus](https://quarkus.io/) — the Supersonic Subatomic
Java Framework.

> ✨ It includes REST API, frontend (Vite + Vue 3 + TypeScript), JWT-based authentication, PostgreSQL integration, and
> Swagger
> documentation.

---

## 🚀 Getting Started

🛠️ Create a `.env` file in the project root:

```
DATASOURCE_USERNAME=<your imagine user>
DATASOURCE_PASSWORD=<your imagine password>
```

Start PostgreSQL and the app:

```
docker compose --env-file .env -f docker/docker-compose.yaml up -d
./gradlew quarkusDev
```

Stop the database:

```
docker compose --env-file .env -f docker/docker-compose.yaml down
```

### ⚙️ Profiles

Configured in `src/main/resources/application.properties`.

| Profile | How to run                                | DB schema | Swagger | SQL / DEBUG logs |
|---------|-------------------------------------------|-----------|---------|------------------|
| dev     | `./gradlew quarkusDev`                    | `dev`     | on      | on               |
| stage   | `java -Dquarkus.profile=stage -jar ...`   | `stage`   | on      | off              |
| prod    | `java -jar ...` (default for built app)   | `prod`    | off     | off              |

Environment variables: `DATASOURCE_URL`, `DATASOURCE_USERNAME`, `DATASOURCE_PASSWORD`, `DB_SCHEMA`, `CORS_ORIGINS`, `BEHIND_PROXY`
(all but `BEHIND_PROXY` are required for `prod`, optional for `dev`/`stage`). Set `BEHIND_PROXY=true` only behind a reverse
proxy that sets `X-Forwarded-For`: login attempts are limited per client address.

### 🔑 JWT keys (not in git)

The private signing key is no longer tracked. Generate a pair and point the app at it:

```
scripts/generate-jwt-keys.sh
export JWT_SIGN_KEY_LOCATION=file:$PWD/.keys/privateKey.pem
export JWT_VERIFY_KEY_LOCATION=file:$PWD/.keys/publicKey.pem
```

The local dev pair in `src/main/resources` (private key gitignored) was regenerated; the old key is **compromised**
(still in git history) and must not be used anywhere. In stage/prod mount a separate private key as a secret and set the
same variables. The tokens carry `upn`, `groups` (role), `given_name`, `family_name`, `email` and `task_statuses`
(task statuses the role can work with). Claims are signed, not encrypted.

### 👥 Roles

Nobody picks a role at registration: new users have no role and no access to tasks. Product owners, business analysts
and scrum masters manage users (`GET /users`, `PATCH /users/{username}`, `DELETE /users/{username}`). The first product
owner is created at startup from `BOOTSTRAP_PRODUCT_OWNER` and `BOOTSTRAP_PRODUCT_OWNER_PASSWORD` (skipped if either is
empty or the user already exists).

### 🧪 Tests

Integration tests run on a real PostgreSQL 17 started by Quarkus Dev Services (Testcontainers, schema `test`, the same Liquibase migrations as the app); Docker must be running:
`./gradlew test`. Test settings live in `src/test/resources/application.properties` (`%test.` overrides).
The test key pair in `src/test/resources` is test-only and is the only key pair kept in git.

### 🗄️ Database schema

Migrations use the changelog parameter `${schema}` (`DB_SCHEMA`; defaults: `dev`, `stage`, `prod` per profile), so each
environment gets only its own schema. Liquibase bookkeeping tables live in `public`.

Changelogs live in `db/changelog/changes`, one file per table with separate change sets for the table, its foreign keys
and its indexes. The files were reorganised, so a database created before that must be recreated:
`docker compose --env-file .env -f docker/docker-compose.yaml down -v`.

### 🩺 Health and metrics

`/q/health` (liveness, readiness, datasource) and `/q/metrics` (Prometheus). In `prod` they are served on the
management port `9000`.

---

## 🔍 Available Endpoints

| Feature       | URL                                                                      |
|---------------|--------------------------------------------------------------------------|
| 🌐 App        | [http://localhost:8080/](http://localhost:8080)                          |
| 🔐 Login Page | [http://localhost:8080/quinoa/login](http://localhost:8080/quinoa/login) |
| 📘 Swagger    | [http://localhost:8080/swagger-ui/](http://localhost:8080/swagger-ui)    |

---

## 💡 Technologies Used

- **Backend**: Quarkus, Hibernate, Liquibase, JWT
- **Frontend**: Vite, Vue 3, Pinia, TypeScript, CSS
- **Database**: PostgreSQL
- **Tests**: JUnit 5, RestAssured, Mockito
- **CI/Build**: Gradle, Jacoco, Docker

---

## 🤝 Author

Made with ❤️ by **Andrejs Krilovs**  
Happy usage and contributions welcome!

📬 Contact me:

- Telegram: [@andrejs_krilovs](https://t.me/andrejs_krilovs)
- WhatsApp: [+371 24770033](https://wa.me/37124770033)
