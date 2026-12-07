# Day 1: How a Backend Works, and Your First Java API

> **Time:** about 1.5 hours. **Goal:** understand what happens between your frontend's `fetch()` call and the server's response, then build and run a real Java endpoint.

---

## 1. The big picture

As a frontend developer you've written this many times:

```ts
const res = await fetch("https://api.example.com/tasks?status=open", {
  headers: { Authorization: "Bearer eyJ..." },
});
const tasks = await res.json();
```

So far the backend has been a black box. Here is what's inside:

```
 Browser (your React app)
     │  1. HTTP request: GET /tasks?status=open
     ▼
 ┌─────────────────────────── Backend server (our Java app) ───────────────────────────┐
 │  2. Web server (Tomcat) accepts the TCP connection and parses the raw HTTP text     │
 │  3. Router (Spring MVC) matches "GET /tasks" to a Java method (a "controller")      │
 │  4. Security checks: is the token valid? is this user allowed to do this?           │
 │  5. Business logic (a "service"): filter, compute, enforce rules                    │
 │  6. Data access (a "repository"): SELECT * FROM tasks WHERE status = 'open'         │
 └──────────────────────────────────────────┬──────────────────────────────────────────┘
                                            ▼
                                  7. Database (PostgreSQL)
     ▲
     │  8. HTTP response: 200 OK + JSON body
 Browser
```

**A backend is a program that listens on a network port, turns HTTP requests into actions on data, and replies with HTTP responses.** Everything else (frameworks, databases, AWS, Kubernetes) exists to make that reliable, secure, and fast for many users at once.

How the pieces map to things you already know:

| Frontend concept | Backend equivalent |
|---|---|
| React Router: `<Route path="/tasks/:id">` | Spring MVC: `@GetMapping("/tasks/{id}")` |
| Component | Controller (handles one area of URLs) |
| Custom hook / util module holding logic | Service class |
| `fetch` wrapper / API client | Repository (talks to the database) |
| TypeScript `type Task = {...}` | Java `record` or class |
| `npm` + `package.json` | Maven + `pom.xml` |
| `npm run dev` | `./mvnw spring-boot:run` |
| `.env` / `import.meta.env` | `application.properties` + environment variables |

---

## 2. HTTP, seen from the server side

HTTP is **plain text** sent over a TCP connection. When your browser runs `fetch("/api/hello?name=Shreyash")`, the server receives roughly this:

```http
GET /api/hello?name=Shreyash HTTP/1.1
Host: localhost:8080
Accept: application/json
User-Agent: Mozilla/5.0 ...
```

and sends back:

```http
HTTP/1.1 200 OK
Content-Type: application/json

{"message":"Hello, Shreyash!","timestamp":"2026-12-07T09:00:00Z"}
```

A request has four parts:

| Part | Example | Who reads it on the backend |
|---|---|---|
| **Method** | `GET`, `POST`, `PUT`, `PATCH`, `DELETE` | The router: it picks which Java method runs |
| **Path + query** | `/api/tasks/42?include=comments` | Router (path), method parameters (query) |
| **Headers** | `Authorization`, `Content-Type`, `Cookie` | Security filters, content negotiation |
| **Body** | `{"title":"Buy milk"}` (POST/PUT/PATCH only) | Converted ("deserialized") into a Java object |

### Methods: what each one *promises*

| Method | Meaning | Safe? (no changes) | Idempotent? (repeating it has the same effect) |
|---|---|---|---|
| GET | Read | Yes | Yes |
| POST | Create / perform an action | No | **No**: two POSTs create two tasks |
| PUT | Replace the whole resource | No | Yes |
| PATCH | Partially update | No | Usually |
| DELETE | Remove | No | Yes |

Idempotency matters on the backend because networks fail and clients retry. Retrying a `PUT` is harmless; blindly retrying a `POST /payments` charges the customer twice.

### Status codes you will actually use

| Code | Meaning | When the backend returns it |
|---|---|---|
| 200 OK | Success | GET, PUT, PATCH |
| 201 Created | Created | POST that created something (plus a `Location` header) |
| 204 No Content | Success, no body | DELETE |
| 400 Bad Request | Client sent invalid data | Validation failed (missing title, bad email) |
| 401 Unauthorized | Not logged in | Missing or invalid token |
| 403 Forbidden | Logged in, but not allowed | Editing someone else's task |
| 404 Not Found | No such resource | `GET /tasks/999` |
| 409 Conflict | State conflict | Email already registered |
| 500 Internal Server Error | Our bug | An unhandled exception. These should be rare |

**Rule of thumb:** 4xx means the client did something wrong; 5xx means the server did. On the frontend you mostly checked `res.ok`. On the backend you *choose* the code, and choosing well makes your API pleasant to use.

---

## 3. REST in one paragraph

REST is a convention for designing URLs: **URLs name things (nouns), methods say what to do (verbs).**

| Action | Good (REST) | Bad |
|---|---|---|
| List tasks | `GET /api/tasks` | `GET /api/getAllTasks` |
| Get one | `GET /api/tasks/42` | `GET /api/getTask?id=42` |
| Create | `POST /api/tasks` | `POST /api/createTask` |
| Update | `PATCH /api/tasks/42` | `POST /api/updateTask` |
| Delete | `DELETE /api/tasks/42` | `GET /api/deleteTask?id=42` (never change data with GET!) |
| Tasks in a project | `GET /api/projects/7/tasks` | `GET /api/tasksForProject?p=7` |

We'll design the full TaskFlow API on Day 5.

---

## 4. Why Java and Spring Boot?

- **Java** is statically typed, like TypeScript but stricter. It runs on the JVM (the Java Virtual Machine), which is very fast for long-running servers. Banks, Amazon, Netflix, and most large enterprises run Java backends.
- **Spring Boot** is the dominant Java web framework. Think of it as Next.js for the backend: opinionated defaults, an embedded web server (Tomcat), and "starters" that bundle common features (web, database, security).

Node and Express would feel more familiar to you, and that's exactly why Java is the better learning choice: it forces you to learn backend ideas (types at the boundary, layered design, dependency injection) that Node lets you skip.

---

## 5. Walk through the code

The project was generated with [start.spring.io](https://start.spring.io), Spring's equivalent of `create-react-app` or `npm create vite`.

```
taskflow-backend/
├── pom.xml                     ← like package.json: dependencies + build config
├── mvnw, mvnw.cmd, .mvn/       ← Maven Wrapper: like npx, downloads Maven for you
├── src/main/java/com/taskflow/
│   ├── TaskflowBackendApplication.java   ← entry point (like main.tsx)
│   └── hello/
│       ├── Greeting.java                 ← response shape (like a TS type)
│       └── HelloController.java          ← our first endpoint
├── src/main/resources/
│   └── application.properties  ← config (like .env)
└── src/test/java/com/taskflow/ ← tests (like *.test.ts)
```

### `TaskflowBackendApplication.java`: the entry point

```java
@SpringBootApplication
public class TaskflowBackendApplication {
    public static void main(String[] args) {
        SpringApplication.run(TaskflowBackendApplication.class, args);
    }
}
```

- Every Java program starts at `public static void main(String[] args)`.
- `@SpringBootApplication` is an **annotation**, metadata attached to code, similar to a TS decorator. It tells Spring: "scan this package and its sub-packages for components, and auto-configure everything you find on the classpath." Because `spring-boot-starter-webmvc` is in `pom.xml`, Spring starts a Tomcat web server on port 8080.

### `Greeting.java`: the response shape

```java
public record Greeting(String message, Instant timestamp) {}
```

This is the Java equivalent of:

```ts
type Greeting = { readonly message: string; readonly timestamp: Date };
```

A `record` is an immutable data class. Java generates the constructor, getters (`message()`, `timestamp()`), `equals`, `hashCode`, and `toString` for you. Spring uses a library called **Jackson** to convert it to JSON automatically.

### `HelloController.java`: the endpoint

```java
@RestController                 // (1)
@RequestMapping("/api")         // (2)
public class HelloController {

    @GetMapping("/hello")       // (3)
    public Greeting hello(@RequestParam(defaultValue = "world") String name) {  // (4)
        return new Greeting("Hello, " + name + "!", Instant.now());              // (5)
    }
}
```

1. `@RestController`: "this class handles HTTP requests, and whatever the methods return should be written as JSON."
2. `@RequestMapping("/api")`: a URL prefix for every method in this class.
3. `@GetMapping("/hello")`: route `GET /api/hello` to this method. Like `app.get("/api/hello", handler)` in Express.
4. `@RequestParam`: read `?name=...` from the query string. If it's missing, use `"world"`. Spring converts types for you: an `int` parameter would be parsed from the string automatically, and you'd get a 400 if parsing failed.
5. Return a plain Java object. Spring serializes it to JSON and sets `Content-Type: application/json` and status `200`.

**The whole request flow:** Tomcat receives the bytes → Spring's `DispatcherServlet` (the router) finds `hello()` → reads `name` from the query → calls your method → Jackson turns the `Greeting` into JSON → Tomcat sends the response.

### `HelloControllerTest.java`: proving it works

The test uses **MockMvc**, which sends fake HTTP requests to your controller without starting a real server. That makes tests fast, like React Testing Library rendering a component without a browser. We'll go deep on testing on Day 9.

---

## 6. Run it yourself

**1. Install Java 17 or newer.**

```bash
java -version        # need 17+
# macOS:   brew install openjdk@17
# Windows: https://adoptium.net
```

**2. Clone the repo and start the server.**

```bash
git clone <your repo url>
cd taskflow-backend
./mvnw spring-boot:run          # Windows: mvnw.cmd spring-boot:run
```

The first run downloads dependencies, which takes a minute (like a first `npm install`). Look for `Tomcat started on port 8080`.

**3. Call the API.** Use your browser, curl, or Postman:

```bash
curl -i "http://localhost:8080/api/hello?name=Shreyash"
```

The `-i` flag prints the status line and headers, so you can see the raw HTTP response from section 2.

**4. Break things on purpose**, and read what comes back:

- `curl -i http://localhost:8080/api/nope`: what status code do you get?
- `curl -i -X POST http://localhost:8080/api/hello`: what status do you get, and why? (Hint: 405, "Method Not Allowed".)

**5. Run the tests.**

```bash
./mvnw test
```

**Recommended editor:** IntelliJ IDEA Community Edition (free). It is to Java what VS Code is to TypeScript. VS Code with the "Extension Pack for Java" also works.

---

## 7. Exercise (do this yourself)

Create a branch `day-01-exercise`, then:

1. **Add `GET /api/health`.** It returns `{"status": "UP", "time": "<current time>"}`. Create a `record` for the response.
2. **Add `GET /api/hello/{name}`.** It takes the name from the *path* instead of the query string. Hint: look up `@PathVariable`.
3. **Add `GET /api/add?a=5&b=7`.** It returns `{"result": 12}`. What happens if you call `/api/add?a=five&b=7`? Note the status code. Why is it a 4xx and not a 5xx?
4. **Write a test for each endpoint** by copying the style in `HelloControllerTest.java`.
5. Commit, push, and open a PR. I'll review it like a senior engineer would.

**Stretch goal:** change the port to 9090 in `application.properties` (search "spring boot server.port").

---

## 8. Check your understanding

Answer these in your PR description or in our chat:

1. What is the difference between a 401 and a 403?
2. Why should `GET` never modify data? (Think about browser prefetching, caches, and crawlers.)
3. Which is idempotent: `POST /tasks` or `PUT /tasks/42`? Why does that matter when the network is flaky?
4. In your own words, what do `@RestController` and `@GetMapping` do?
5. Where does the conversion from a Java object to JSON happen, and which library does it?

**Tomorrow, Day 2:** Java for TypeScript developers. We'll translate everything you know (types, interfaces, generics, `map`/`filter`, `null`/`undefined`, async) into Java.
