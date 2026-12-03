# Private School e-Service

A school portal for four roles. Administrators set up accounts, classrooms, enrollment, parent links, and tuition records. Teachers publish coursework and grades for their assigned classrooms. Students see their own work and grades. Parents see schoolwork for their linked children, payment history, and an inbox for grade and assignment updates.

**Stack** · Java 17 · Spring Boot 3.5 · Spring Security · JWT · Spring Data JPA · MariaDB · React 18 · Docker Compose · GitHub Actions

## Run locally with Docker

1. Copy `.env.example` to `.env`. Fill in `DB_PASSWORD`, `JWT_SECRET`, and `BOOTSTRAP_ADMIN_PASSWORD`. The JWT signing key must be Base64-encoded and contain at least 32 random bytes. You can generate one with `openssl rand -base64 32`, or with PowerShell 7:

   ```powershell
   [Convert]::ToBase64String([System.Security.Cryptography.RandomNumberGenerator]::GetBytes(32))
   ```

2. Start the services with `docker compose up --build`, then open [the local portal](http://localhost:8080). Sign in with your bootstrap administrator email and password. The bootstrap process creates the account once. You can set `BOOTSTRAP_ADMIN_ENABLED=false` and remove the bootstrap password from `.env` after setup.
3. Create a classroom, a teacher, a parent and a student. In **Class and family links**, assign the teacher to the class, enroll the student and link the parent. Sign in as the teacher to post a grade or assignment, then sign in as the parent to see the update. The notification worker runs every three seconds and the parent inbox polls every five seconds.

Compose publishes the portal on loopback. Nginx proxies requests under `/api` to Spring Boot. MariaDB stores the records and notification queue on a named volume. This is a local demo setup with Hibernate schema updates. For a new installation, use a fresh MariaDB database. Data from the upstream PostgreSQL environment requires a separate migration.

## Verify changes

| Check | Command or location |
| --- | --- |
| Backend tests and JAR | `bash ./mvnw verify` or `.\mvnw.cmd verify` on Windows |
| Frontend bundle | From `frontend`, run `npm ci` and `npm run build` with Node.js 24 |
| Compose configuration | `docker compose config --quiet` after filling in `.env` |
| CI | [ci.yml](.github/workflows/ci.yml) checks the backend against a MariaDB service, builds React, and builds both container images |

The local Maven suite defaults to an isolated in-memory H2 database. The workflow supplies a disposable MariaDB test database through `SCHOOL_TEST_DB_*`. Never target the application database with the test profile because the tests recreate its schema.

## Interview preparation

Start with [INTERVIEW_GUIDE.md](INTERVIEW_GUIDE.md) for the request flow, code locations, practice questions, and wording for the revised stack. [CAHIER_DES_CHARGES.md](CAHIER_DES_CHARGES.md) contains the original project requirements.
