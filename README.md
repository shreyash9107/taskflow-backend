# TaskFlow Backend

A task manager REST API built with **Java 17 + Spring Boot**, created step by step as a 30-day course in backend development.

- Curriculum: [CURRICULUM.md](CURRICULUM.md)
- Daily lessons: [`docs/`](docs)

## Prerequisites

- **Java 17+.** Check with `java -version`. Install with `brew install openjdk@17` on macOS, or use [Adoptium](https://adoptium.net) on any OS.
- You do **not** need to install Maven. The repo includes the Maven Wrapper (`./mvnw`), which downloads the right version for you, much like `npx`.

## Run it

```bash
./mvnw spring-boot:run        # starts the server on http://localhost:8080
```

```bash
curl "http://localhost:8080/api/hello?name=Shreyash"
```

## Test it

```bash
./mvnw test
```
