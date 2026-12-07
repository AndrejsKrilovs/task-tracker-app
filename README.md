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

Environment variables: `DATASOURCE_URL`, `DATASOURCE_USERNAME`, `DATASOURCE_PASSWORD`, `DB_SCHEMA`, `CORS_ORIGINS`
(required for `prod`, optional for `dev`/`stage`).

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
