# Private School e-Service interview guide

## Start with one workflow

“Private School e-Service is a web portal for school administrators, teachers, parents, and students. An administrator creates accounts and links them to classrooms. A teacher can post a grade only for a student in one of their assigned classrooms. The grade and a pending parent notification go into MariaDB in the same transaction. A scheduled Spring job delivers the notification to the parent inbox, and the React dashboard polls for updates.”

Open [TeacherController.java](src/main/java/ma/ecole/api/controller/TeacherController.java) and find `assignGrade`. Follow it into [TeacherService.java](src/main/java/ma/ecole/api/service/TeacherService.java), then [NotificationService.java](src/main/java/ma/ecole/api/service/NotificationService.java). This covers the REST API, access checks, JPA, transactions, and asynchronous processing in one example.

```mermaid
sequenceDiagram
    participant T as Teacher dashboard
    participant A as Spring Boot API
    participant D as MariaDB
    participant W as Spring scheduler
    participant P as Parent dashboard
    T->>A: POST grade with bearer token
    A->>D: Check current teacher and class membership
    A->>D: Save grade and queue notification in one transaction
    A-->>T: Return grade response after commit
    W->>D: Mark pending rows delivered
    P->>A: GET parent inbox with bearer token
    A->>D: Read delivered rows for linked children
    A-->>P: Return notification summaries
```

## Where to open the code

| Topic | What to show |
| --- | --- |
| Java 17 and Spring Boot 3 | [pom.xml](pom.xml) sets Java 17 and Spring Boot 3.5. [NotificationResponse.java](src/main/java/ma/ecole/api/dto/NotificationResponse.java) is a Java record used as an API projection. |
| Login and BCrypt | [AuthController.java](src/main/java/ma/ecole/api/controller/AuthController.java) accepts the login and [AuthService.java](src/main/java/ma/ecole/api/service/AuthService.java) authenticates through Spring Security. [AdminService.java](src/main/java/ma/ecole/api/service/AdminService.java) encodes passwords before persisting accounts. |
| Stateless JWT | [JwtTokenProvider.java](src/main/java/ma/ecole/api/security/JwtTokenProvider.java) signs and parses the token. [JwtAuthenticationFilter.java](src/main/java/ma/ecole/api/security/JwtAuthenticationFilter.java) loads the account and its current authorities on each authenticated request. [SecurityConfig.java](src/main/java/ma/ecole/api/security/SecurityConfig.java) configures statelessness and route permissions. |
| Resource permissions | [TeacherService.java](src/main/java/ma/ecole/api/service/TeacherService.java) checks class membership. [ParentService.java](src/main/java/ma/ecole/api/service/ParentService.java) scopes child lookups to the signed-in parent. [StudentController.java](src/main/java/ma/ecole/api/controller/StudentController.java) gets the student ID from the authenticated user. |
| MariaDB and JPA | [application.yml](src/main/resources/application.yml) configures the MariaDB connection. [Student.java](src/main/java/ma/ecole/api/entity/Student.java) shows the classroom and parent foreign keys. [Payment.java](src/main/java/ma/ecole/api/entity/Payment.java) uses an exact decimal amount and prevents duplicate student/month records. |
| Notification delivery | [ParentNotification.java](src/main/java/ma/ecole/api/entity/ParentNotification.java) holds pending and delivered state. [NotificationDispatcher.java](src/main/java/ma/ecole/api/config/NotificationDispatcher.java) schedules delivery. [ParentNotificationRepository.java](src/main/java/ma/ecole/api/repository/ParentNotificationRepository.java) delivers pending rows and filters the inbox by current parent. |
| React 18 | [package.json](frontend/package.json) pins React 18. [main.jsx](frontend/src/main.jsx) uses `createRoot`. [App.jsx](frontend/src/App.jsx) selects the dashboard and holds the token in memory. [api.js](frontend/src/api.js) attaches the bearer token. [Schoolwork.jsx](frontend/src/Schoolwork.jsx) shows the parent and student screens. |
| Docker | [compose.yaml](compose.yaml) defines the database, API, and web services. The [API Dockerfile](Dockerfile) builds the Java JAR and the [frontend Dockerfile](frontend/Dockerfile) builds React and serves it with Nginx. [nginx.conf](frontend/nginx.conf) forwards the API requests. |
| GitHub Actions | [ci.yml](.github/workflows/ci.yml) is triggered by pushes and pull requests. It runs Maven tests with a MariaDB service, builds the React bundle from the lockfile, then builds both Docker images. |
| Verification | [The integration test](src/test/java/ma/ecole/api/PriavteSchoolEserviceApplicationTests.java) logs in through the real API, checks cross-role and cross-record denial, forces a rollback, and checks repeat dispatch and payment uniqueness. |

## Questions to practice

- **How does JWT work here?** Login checks the password against a BCrypt hash. The API returns a signed JWT with the account email as subject, plus issuer and expiration. The filter verifies the token and reloads the account's current role from the database, so route authorization is based on the account as it exists now. The JWT is signed and its payload is readable. The React session clears on a page reload or sign-out. A copied token can remain valid until expiration.
- **What is the difference between role and record access?** A `TEACHER` can enter the teacher API, but the service must still check the teacher's class before accepting a grade. A parent lookup checks both the child ID and the current parent ID. A missing or invalid token yields 401, a disallowed role or classroom operation yields 403, and a child outside the parent's scope yields 404.
- **What if the grade save fails or the server stops?** A rollback removes the grade and pending notice together. Once committed, the pending row survives a server restart. The scheduler updates only rows with an empty delivery timestamp. Repeated dispatch leaves delivered rows unchanged. A failed batch can be retried on a later scheduler tick.
- **Why did you use MariaDB for notifications?** The app already needs a relational transaction and delivers to its own inbox. One database lets it commit the domain record and pending notice together. The trade-offs are polling latency, load on the database, and a dispatcher that processes whole pending batches. For an external message broker or email delivery, I would discuss a transactional outbox with a relay, bounded batches, and idempotent consumers.
- **Is this a microservices architecture?** It runs one Spring Boot API with controllers, services, repositories, and a scheduled worker in the same process. Compose runs the API, web server, and database in distinct containers. The Java application is a layered monolith.
- **What happens when tuition is recorded twice?** MariaDB enforces one record per student and billing month, and the API returns 409 on duplicate records. The admin records a payment received by the school. The operation is an internal ledger entry.
- **What does CI verify?** The Maven job verifies the application against a temporary MariaDB instance. The frontend job makes a production build using the committed lockfile. The final job builds the two images. Deployment and image publication are future work.

## Scope and CV wording

The upstream commit `8fd2285` already had Java, Spring Boot, JWT and role-based routes, core school entities, an Angular frontend, and PostgreSQL configuration. This workspace revision uses React 18 and MariaDB, adds a parent notification queue and the scoped school workflows, and includes Docker and a build-and-test pipeline. Describe the original version and the changes you can explain from this revision as distinct stages of the project.

The school entry on the submitted CV lists Angular, PostgreSQL, MongoDB, Kafka, and Spring Cloud. The workspace revision uses a single MariaDB database and database-backed asynchronous notifications. An updated entry could read:

> **Private School e-Service** · Java 17, Spring Boot 3, Spring Security, JWT, MariaDB, React 18, Docker, GitHub Actions  
> School portal with four-role access control, classroom-scoped grading, parent access to linked children’s schoolwork, and asynchronous in-app notifications backed by MariaDB.

Course materials are shared as external links. Tuition payments are administrative records and the application has no payment processor. The inbox delivers in-app only. These are useful boundaries to explain if asked to walk through the platform live.
