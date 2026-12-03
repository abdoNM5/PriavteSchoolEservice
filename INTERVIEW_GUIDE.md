# Private School e-Service interview guide

## A 45-second overview

“Private School e-Service is a portal for administrators, teachers, parents, and students. Angular calls the school API through Spring Cloud Gateway. Spring Security verifies a JWT and checks the user's role and access to the requested record. PostgreSQL stores school records and relationships. MongoDB stores structured course content. When a teacher posts a grade or assignment, the API records a notification in the same PostgreSQL transaction and publishes it to Kafka asynchronously. A consumer stores the notification in the parent's inbox.”

The original project already contained an Angular shell, a Spring Boot API, JWT authentication, and the core PostgreSQL data model. This revision adds the gateway, a MongoDB material workflow, a Kafka notification workflow, and working Angular screens for the four roles.

## Walkthrough 1 · A grade reaches the parent inbox

1. The teacher selects a classroom and student in [the Angular teacher dashboard](frontend/src/app/components/teacher-dashboard/teacher-dashboard.ts). [The interceptor](frontend/src/app/services/auth.interceptor.ts) adds the bearer token. [The gateway route](gateway/src/main/resources/application.yml) forwards the request to the API.
2. [JwtAuthenticationFilter](src/main/java/ma/ecole/api/security/JwtAuthenticationFilter.java) verifies the JWT and loads the account's current authorities. [SecurityConfig](src/main/java/ma/ecole/api/security/SecurityConfig.java) grants access to the teacher API. [TeacherService.assignGrade](src/main/java/ma/ecole/api/service/TeacherService.java) checks that the teacher is assigned to the student's class.
3. The service saves the grade and calls [NotificationService.queueForParent](src/main/java/ma/ecole/api/service/NotificationService.java). Both the grade and the PostgreSQL outbox row commit together. Assignment creation follows the same pattern for linked parents of students in the classroom.
4. [NotificationOutboxPublisher](src/main/java/ma/ecole/api/notification/NotificationOutboxPublisher.java) picks pending rows in batches of up to 20, publishes their JSON to `school.notifications.v1`, then records `publishedAt` after Kafka acknowledges the send.
5. [ParentNotificationListener](src/main/java/ma/ecole/api/notification/ParentNotificationListener.java) consumes the JSON. The inbox insert uses the event ID as a primary key with `ON CONFLICT DO NOTHING`. [The parent dashboard](frontend/src/app/components/parent-dashboard/parent-dashboard.ts) polls the inbox every five seconds.

```mermaid
sequenceDiagram
    participant T as Angular teacher
    participant G as Spring Cloud Gateway
    participant A as School API
    participant D as PostgreSQL
    participant K as Kafka
    participant P as Angular parent
    T->>G: Post grade with JWT
    G->>A: Forward HTTP request
    A->>D: Check teacher and classroom membership
    A->>D: Commit grade and outbox row together
    A-->>G: Return grade response
    G-->>T: Forward response
    A->>K: Publisher sends pending event
    K-->>A: Acknowledge publish
    A->>D: Mark outbox row published
    K->>A: Listener consumes event
    A->>D: Insert inbox entry once per event ID
    P->>G: Poll notifications
    G->>A: Forward HTTP request
    A->>D: Read the parent's authorized inbox
    A-->>G: Return notifications
    G-->>P: Forward response
```

## Walkthrough 2 · A student opens course materials

1. The teacher creates the course metadata in PostgreSQL. A separate authenticated request writes the material sections to MongoDB.
2. [CourseMaterialService](src/main/java/ma/ecole/api/service/CourseMaterialService.java) first checks the teacher's classroom assignment or the student's current enrollment using [CourseRepository](src/main/java/ma/ecole/api/repository/CourseRepository.java).
3. [CourseMaterial](src/main/java/ma/ecole/api/material/CourseMaterial.java) maps one MongoDB document per course. Its identifier is the PostgreSQL course ID and its sections have headings and text.
4. [The student dashboard](frontend/src/app/components/student-dashboard/student-dashboard.ts) loads the document when the student opens a course. A course can exist before materials are published. Each write targets one database, so this flow has no transaction spanning PostgreSQL and MongoDB.

## Code map

| Technology | Where to look |
| --- | --- |
| Spring Boot 3 and Java 17 | [API pom.xml](pom.xml) and [Spring Boot entry point](src/main/java/ma/ecole/api/PriavteSchoolEserviceApplication.java) |
| Spring Security and JWT | [AuthService](src/main/java/ma/ecole/api/service/AuthService.java), [JwtTokenProvider](src/main/java/ma/ecole/api/security/JwtTokenProvider.java), and [SecurityConfig](src/main/java/ma/ecole/api/security/SecurityConfig.java) |
| Spring Cloud Gateway | [Gateway pom.xml](gateway/pom.xml) imports the Spring Cloud BOM. The [route configuration](gateway/src/main/resources/application.yml) defines the upstream API. |
| Angular | [App routes](frontend/src/app/app.routes.ts) map roles to screens and [the interceptor](frontend/src/app/services/auth.interceptor.ts) forwards the JWT. |
| PostgreSQL | [API configuration](src/main/resources/application.yml), [Student](src/main/java/ma/ecole/api/entity/Student.java), and [NotificationOutbox](src/main/java/ma/ecole/api/entity/NotificationOutbox.java) |
| MongoDB | [CourseMaterial](src/main/java/ma/ecole/api/material/CourseMaterial.java) and [MongoDB repository](src/main/java/ma/ecole/api/material/CourseMaterialRepository.java) |
| Kafka | [Topic and retry configuration](src/main/java/ma/ecole/api/config/NotificationKafkaConfig.java), [event contract](src/main/java/ma/ecole/api/notification/SchoolNotificationEvent.java), [publisher](src/main/java/ma/ecole/api/notification/NotificationOutboxPublisher.java), and [listener](src/main/java/ma/ecole/api/notification/ParentNotificationListener.java) |
| Docker | [Compose services](compose.yaml), [Java Dockerfile](Dockerfile), [frontend Dockerfile](frontend/Dockerfile), and [MongoDB user initialization](docker/mongo-init.js) |
| Verification | [API test](src/test/java/ma/ecole/api/PriavteSchoolEserviceApplicationTests.java) and [gateway forwarding test](gateway/src/test/java/ma/ecole/gateway/SchoolGatewayApplicationTests.java) |

## Questions to practise

- **What does JWT do here?** BCrypt verifies the password on login. The API signs a time-limited JWT. Each authenticated request verifies its signature, issuer, and expiry, then reads the account's current authorities from PostgreSQL. The backend keeps no HTTP session. Logging out removes the token from the browser tab, and an already copied token stays valid until expiry.
- **How does role access differ from record access?** The role lets a teacher reach teacher routes. A separate service check verifies their assignment to that classroom. Parent requests scope the lookup to the current parent ID and child ID. Angular route guards guide navigation. Server-side checks protect the records.
- **Why use two databases?** PostgreSQL handles joins, membership, and transactional records. MongoDB stores a nested document with a variable number of content sections. PostgreSQL remains authoritative for access permissions.
- **Why use an outbox instead of sending Kafka from the grade request?** Saving the grade and outbox row together preserves the notification through a broker outage or API restart. A direct database write followed by a broker send could commit the grade and lose the notification if the process stopped between those operations.
- **Can the same notification arrive twice?** Yes. If Kafka acknowledges a send and the publisher stops before marking the outbox row, the row is retried. The consumer uses the event UUID to keep one inbox entry. It uses the parent ID as the Kafka key so one parent's events share a partition.
- **What happens on errors?** The publisher leaves an unacknowledged outbox row pending. The Kafka consumer retries processing failures and forwards records that exhaust retries to the dead-letter topic. The demo does not replay that topic automatically.
- **Is this a microservices architecture?** An independently packaged Spring Cloud gateway fronts one school domain service. The Kafka publisher and listener are part of that service. The boundaries you can show are the HTTP gateway, the two database roles, and the Kafka interface.
- **What did the tests actually run?** The API tests use H2, a MongoDB repository double, and a Kafka publisher double. They exercise HTTP authorization, record access, rollback, acknowledgment handling, replay, and inbox scope. The gateway test forwards an HTTP request to a local backend stub. A Compose run exercises the real infrastructure.

Notifications are delivered to the parent portal. Tuition entries record payment received by the school. Course materials in MongoDB consist of text sections. Existing course metadata can also contain external resource links.
