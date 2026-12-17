# spring-debugger-jpa-db-docker

A small Spring Boot 4 / Spring Data JPA command-line app for testing **datasource creation** in
**Spring Debugger** and **Hibernate debugger** (IntelliJ IDEA).

The datasource is configured in `application.properties` and points to PostgreSQL on `localhost:25432`.
Spring Boot does not start Docker for this configuration: start the database with Docker Compose
first, then start the app.

## Requirements

- JDK 25
- Docker (Docker Desktop must be running)

## Run

1. Start PostgreSQL:

   ```shell
   docker compose up -d
   ```

   Wait until `docker compose ps` shows the `postgres` service as `healthy`.

2. Start the app:

   ```shell
   ./mvnw spring-boot:run
   ```

   Or run `SpringDebuggerJpaDbDockerApplication` from the IDE (use Debug to test the debuggers).

3. Stop PostgreSQL when you are done:

   ```shell
   docker compose down
   ```

On startup the app:

1. Connects to the running PostgreSQL container. If the container is not running, the app fails to start.
2. Uses the existing `books` table. Hibernate does not create or change the schema (`spring.jpa.hibernate.ddl-auto=none`).
3. Runs `BookCommandLineRunner`, which:
   - creates 5 `Book` entities,
   - finds "Effective Java" by title and edits it,
   - deletes all books.
4. Exits. There is no web server. The container keeps running.

## Database

| Property | Value                                  |
|----------|----------------------------------------|
| Image    | `postgres:18-alpine`                   |
| Database | `spring-debugger-jpa-db-docker`        |
| User     | `demo-user`                            |
| Password | `demo-pass`                            |
| Port     | `25432` on the host, mapped to `5432`  |

Port `25432` doesn't clash with a local PostgreSQL on 5432. If you change the mapping in
`compose.yaml`, change `spring.datasource.url` in `application.properties` too.

### Init scripts and data volume

The data is stored in the `spring-debugger-jpa-db-volume` Docker volume. On the first start, when
the volume is empty, PostgreSQL runs the scripts from `src/main/resources/sql-scripts` in
alphabetical order. `ddl_Book.sql` creates the `books` table and inserts one row.

Later starts reuse the volume and do not run the scripts again. To run them again after you change
them, remove the volume:

```shell
docker compose down -v
docker compose up -d
```

## Project structure

| File                          | Description                                 |
|-------------------------------|---------------------------------------------|
| `Book.java`                   | JPA entity (`id`, `title`, `author`, `publicationYear`) |
| `BookRepository.java`         | `JpaRepository` with `findByTitle`          |
| `BookCommandLineRunner.java`  | Create, find and edit, then delete scenario |
| `application.properties`      | Datasource and JPA settings                 |
| `sql-scripts/ddl_Book.sql`    | Init script: `books` table and one row      |
| `compose.yaml`                | PostgreSQL service                          |

## Useful breakpoints

- `BookCommandLineRunner.run`: the datasource and `EntityManagerFactory` are already created here.
- `BookCommandLineRunner.editBook`: entity loaded by a derived query, then changed and saved.
- `BookCommandLineRunner.deleteAllBooks`: `deleteAll` loads every entity and then removes them one by one.
