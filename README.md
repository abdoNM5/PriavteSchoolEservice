# Private School e-Service

A school portal for administrators, teachers, parents, and students. Administrators manage accounts, classroom assignments, enrollment, and tuition records. Teachers publish coursework and grades for their classrooms. Students access assigned work and course materials. Parents see schoolwork for their linked children and receive asynchronous grade and assignment notifications.

**Stack** · Spring Boot 3 · Spring Security · JWT · Spring Cloud Gateway · Angular · PostgreSQL · MongoDB · Apache Kafka · Docker Compose

## Architecture

| Component | Responsibility |
| --- | --- |
| Angular 21 and Nginx | Four role-specific dashboards and a same-origin `/api` proxy |
| Spring Cloud Gateway | Routes `/api/v1/**` to the school API and forwards the bearer token |
| Spring Boot school API | Authenticates requests, enforces role and record access, serves school workflows, and hosts the Kafka publisher and listener |
| PostgreSQL | Accounts, classroom membership, course metadata, grades, tuition, notification outbox, and parent inbox |
| MongoDB | Structured course material documents keyed by the PostgreSQL course ID |
| Kafka | Asynchronous delivery from the outbox publisher to the parent inbox consumer |

## Run locally

1. Copy `.env.example` to `.env` and set the PostgreSQL password, both MongoDB passwords, a bootstrap admin password of at least 12 characters, and a Base64-encoded JWT key with at least 32 random bytes. Generate the key with `openssl rand -base64 32` or, in PowerShell 7:

   ```powershell
   [Convert]::ToBase64String([System.Security.Cryptography.RandomNumberGenerator]::GetBytes(32))
   ```

2. Run `docker compose up --build` and open [the local school portal](http://localhost:8080). The Angular app uses Nginx to reach the gateway. Use the administrator credentials from `.env` to sign in.
3. Create a classroom, teacher, student, and parent. Assign the teacher, enroll the student in the classroom, and link the parent. Sign in as the teacher to create a course and add material sections. Sign in as the student to read those sections. Post a grade or assignment and check the parent's inbox after a few seconds.

The Compose stack uses local Docker volumes. MongoDB creates the application database user when its data directory is initialized. After creating the first administrator, turn off `BOOTSTRAP_ADMIN_ENABLED` and remove its password from `.env`. The broker is a single-node local KRaft broker. Only the web port is published on the host.

## Verify builds

- **School API** runs with Java 17. Use `bash ./mvnw verify` or `.\mvnw.cmd verify` on Windows.
- **Spring Cloud Gateway** uses the same wrapper with `-f gateway/pom.xml verify`.
- **Angular** requires Node.js 24 for the supplied container setup. In `frontend`, run `npm ci`, `npm run build`, and `npm test -- --watch=false`.
- **Compose** can be checked with `docker compose config --quiet` after filling in `.env`.

The API tests use H2 in PostgreSQL compatibility mode and test doubles for MongoDB and the Kafka broker. The gateway test forwards a real local HTTP request to a test backend. The Compose demo provides the real PostgreSQL, MongoDB, and Kafka services.

## Interview preparation

Start with [the interview guide](INTERVIEW_GUIDE.md). It walks through the Kafka and MongoDB request flows, maps the stack to source files, and gives practice questions. [The original requirements](CAHIER_DES_CHARGES.md) describe the wider project scope.
