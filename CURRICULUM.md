# TaskFlow: 30-Day Backend Curriculum (Java + Spring Boot)

**Goal:** go from frontend developer to someone who can design, build, secure, and deploy a production-style backend.

**The project:** one app, **TaskFlow**, a task manager (think a mini Trello or Jira) with users, projects, tasks, comments, and file attachments. Every day adds one concept to the same codebase.

**Each day has:**

1. A lesson in `docs/day-XX.md`, written for a frontend developer.
2. The code for that concept, in its own PR.
3. An exercise you complete yourself, in your own PR, which I review.

Plan for 1–2 hours a day.

---

## Phase 1: Foundations (Days 1–4)

| Day | Topic | You will be able to... |
|---|---|---|
| 1 | How a backend works: HTTP, REST, JSON, the request lifecycle. Your first Spring Boot endpoint | Explain what happens between `fetch()` and the database, and run a Java API locally |
| 2 | Java for TypeScript developers: types, classes, records, interfaces, generics, collections, streams, null handling, exceptions | Read and write everyday Java confidently |
| 3 | Build tools and project structure: Maven (Java's npm), `pom.xml`, dependencies, packages, how Spring Boot starts | Add dependencies and understand every file in the repo |
| 4 | Spring core ideas: beans, dependency injection, annotations, configuration (`application.properties`, profiles) | Explain *why* Spring "magically" wires things together |

## Phase 2: Building APIs (Days 5–9)

| Day | Topic | You will be able to... |
|---|---|---|
| 5 | REST API design: resources, URLs, verbs, status codes, idempotency, versioning | Design a clean API contract before writing code |
| 6 | Full CRUD for `Task` (in-memory): `@GetMapping`, `@PostMapping`, `@PutMapping`, `@PatchMapping`, `@DeleteMapping`, path and query parameters, request bodies | Build a complete CRUD API |
| 7 | Layered architecture: controller → service → repository, DTOs vs entities | Structure code the way real teams do |
| 8 | Validation and error handling: Bean Validation, `@ControllerAdvice`, consistent error responses | Return useful 400/404/409 errors instead of stack traces |
| 9 | Testing: JUnit 5, Mockito, `MockMvc`, unit vs integration tests | Write tests that cover your API |

## Phase 3: Databases (Days 10–14)

| Day | Topic | You will be able to... |
|---|---|---|
| 10 | SQL fundamentals: tables, keys, `SELECT`/`INSERT`/`UPDATE`/`DELETE`, joins, indexes. PostgreSQL setup | Query a database by hand |
| 11 | Connecting Spring to PostgreSQL: JDBC, connection pools, Spring Data JPA, Hibernate, entities | Save tasks to a real database |
| 12 | Schema migrations with Flyway: why you never edit tables by hand in production | Change a database schema safely |
| 13 | Relationships: users → projects → tasks → comments (one-to-many, many-to-many), the N+1 query problem | Model real-world data |
| 14 | Pagination, sorting, filtering, search, transactions | Build list endpoints that scale |

## Phase 4: Security and Frontend Integration (Days 15–19)

| Day | Topic | You will be able to... |
|---|---|---|
| 15 | Authentication vs authorization, sessions vs tokens, how JWT works | Choose the right auth approach |
| 16 | Spring Security: sign up and log in, BCrypt password hashing, issuing JWTs | Build login securely |
| 17 | Protecting endpoints: roles, "only the owner can edit this task" | Enforce who can do what |
| 18 | CORS, cookies, and connecting a React frontend to this API | Call your own backend from your own frontend |
| 19 | API docs with OpenAPI/Swagger, logging, environment config and secrets | Make the API usable and debuggable by others |

## Phase 5: Docker, AWS, CI/CD (Days 20–25)

| Day | Topic | You will be able to... |
|---|---|---|
| 20 | Docker: images, containers, Dockerfile, docker-compose (app + Postgres) | Run the whole stack with one command |
| 21 | AWS fundamentals: regions, IAM users/roles/policies, billing alarms, the CLI | Use AWS safely without surprise bills |
| 22 | Amazon RDS: hosted PostgreSQL, security groups, connecting from the app | Run your database in the cloud |
| 23 | Amazon S3: task file attachments with presigned URLs | Store and serve files at scale |
| 24 | Deploying the API (AWS App Runner or ECS Fargate), environment variables, HTTPS | Put your API on the internet |
| 25 | CI/CD with GitHub Actions: test on every PR, deploy on merge | Ship automatically and safely |

## Phase 6: Production Concepts (Days 26–30)

| Day | Topic | You will be able to... |
|---|---|---|
| 26 | Kubernetes, concepts only: pods, deployments, services, ingress, scaling, and why teams adopt it (and when not to) | Talk about K8s in a design discussion or interview |
| 27 | Observability: logs, metrics, traces, Micrometer, Prometheus, OpenTelemetry, and where Chronosphere fits | Understand how production systems are monitored |
| 28 | Performance: caching (Redis), async jobs, rate limiting | Make a slow endpoint fast |
| 29 | System design basics: scaling reads and writes, queues, microservices vs monolith | Reason about architecture trade-offs |
| 30 | Capstone: you add a new feature end to end (DB migration → API → tests → deploy), and we review it | Prove you can do it alone |
