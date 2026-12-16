# spring-debugger-jpa-db-docker

A small Spring Boot 4 / Spring Data JPA command-line app for testing **datasource creation** in
**Spring Debugger** and **Hibernate debugger** (IntelliJ IDEA).

The datasource is not configured in `application.properties`. Spring Boot's Docker Compose support
starts PostgreSQL from `compose.yaml` and builds the connection details at runtime, so the URL,
user and port are known only while the app runs.

## Requirements

- JDK 25
- Docker (Docker Desktop must be running)

## Run

```shell
./mvnw spring-boot:run
```

Or run `SpringDebuggerJpaDbDockerApplication` from the IDE (use Debug to test the debuggers).

On startup the app:

1. Starts the `postgres:18-alpine` container (`compose.yaml`) and stops it on exit.
2. Creates the `books` table (`ddl-auto=create-drop`).
3. Runs `BookCommandLineRunner`, which:
   - creates 5 `Book` entities,
   - finds "Effective Java" by title and edits it,
   - deletes all books.
4. Exits. There is no web server.

SQL is printed to the console (`spring.jpa.show-sql=true`).

## Database

| Property | Value                                  |
|----------|----------------------------------------|
| Image    | `postgres:18-alpine`                   |
| Database | `spring-debugger-jpa-db-docker`        |
| User     | `demo-user`                            |
| Password | `demo-pass`                            |
| Port     | random host port, mapped to `5432`     |

The host port is random so it doesn't clash with a local PostgreSQL on 5432. To see it, run
`docker compose ps` while the app is running. For a fixed port, change the mapping in
`compose.yaml`, e.g. `"15432:5432"`.

## Project structure

| File                          | Description                                 |
|-------------------------------|---------------------------------------------|
| `Book.java`                   | JPA entity (`id`, `title`, `author`, `publicationYear`) |
| `BookRepository.java`         | `JpaRepository` with `findByTitle`          |
| `BookCommandLineRunner.java`  | Create, find and edit, then delete scenario |
| `compose.yaml`                | PostgreSQL service                          |

## Useful breakpoints

- `BookCommandLineRunner.run`: the datasource and `EntityManagerFactory` are already created here.
- `BookCommandLineRunner.editBook`: entity loaded by a derived query, then changed and saved.
- `BookCommandLineRunner.deleteAllBooks`: `deleteAll` loads every entity and then removes them one by one.
