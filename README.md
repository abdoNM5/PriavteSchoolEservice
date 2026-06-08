# 🏫 Ecole Privée Management Platform (Private School e-Service)

[![Java 17](https://img.shields.io/badge/Java-17+-ED8B00?style=for-the-badge&logo=java&logoColor=white)](https://www.java.com/)
[![Spring Boot](https://img.shields.io/badge/Spring_Boot-3-6DB33F?style=for-the-badge&logo=spring-boot&logoColor=white)](https://spring.io/projects/spring-boot)
[![Spring Security](https://img.shields.io/badge/Spring_Security-JWT-6DB33F?style=for-the-badge&logo=spring-security&logoColor=white)](https://spring.io/projects/spring-security)
[![Spring Cloud](https://img.shields.io/badge/Spring_Cloud-Microservices-6DB33F?style=for-the-badge&logo=spring&logoColor=white)](https://spring.io/projects/spring-cloud)
[![Angular](https://img.shields.io/badge/Angular-DD0031?style=for-the-badge&logo=angular&logoColor=white)](https://angular.io/)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-316192?style=for-the-badge&logo=postgresql&logoColor=white)](https://www.postgresql.org/)
[![MongoDB](https://img.shields.io/badge/MongoDB-4EA94B?style=for-the-badge&logo=mongodb&logoColor=white)](https://www.mongodb.com/)
[![Docker](https://img.shields.io/badge/Docker-2496ED?style=for-the-badge&logo=docker&logoColor=white)](https://www.docker.com/)
[![GitHub Actions](https://img.shields.io/badge/GitHub_Actions-CI%2FCD-2088FF?style=for-the-badge&logo=github-actions&logoColor=white)](https://github.com/features/actions)
[![Kafka](https://img.shields.io/badge/Kafka-231F20?style=for-the-badge&logo=apache-kafka&logoColor=white)](https://kafka.apache.org/)

> **Note:** This project demonstrates an enterprise-grade architecture using a core tech stack highly aligned with top-tier software engineering standards and R&D roles (such as Oracle R&D). 

A comprehensive and scalable Private School Management Platform designed to streamline administration, modernize teacher-parent communication, and track student progress. Built with a robust **Java Spring Boot backend**, **REST APIs**, and a modern **Angular frontend**, all containerized using **Docker** and managed via **CI/CD pipelines**.

## 🚀 Core Tech Stack Highlights

This project heavily utilizes industry-standard technologies with a focus on scalable and secure systems:

### Backend Architecture
- **Java 17+ & Spring Boot 3**: Serves as the resilient backbone of the application, utilizing a layered architecture for clean, maintainable code.
- **Spring Security (JWT)**: Implements robust, stateless authentication and authorization to secure endpoints across 4 distinct user roles (ADMIN, TEACHER, PARENT, STUDENT).
- **Spring Cloud (Microservices)**: Designed with modularity and separation of concerns to easily scale into a full microservices architecture.
- **REST APIs**: Well-structured, fully documented RESTful services connecting the frontend and potential mobile clients to the backend core.

### Frontend
- **Angular (or React)**: A dynamic and responsive Single Page Application (SPA) providing tailored dashboards for different system actors, emphasizing reusable components and modern state management.

### Databases
- **PostgreSQL / MySQL / Oracle DB**: Primary relational databases handling structured data (Users, Classes, Grades, Payments) with strong ACID compliance.
- **MongoDB**: NoSQL database seamlessly integrated for flexible document storage (Course materials, assignments, unstructured announcements).

### DevOps & Deployment
- **Docker & Docker Compose**: Full containerization of the application, databases, and message brokers, ensuring environment consistency from local development to production.
- **Git & GitHub**: Distributed version control system following best practices for branching and collaboration.
- **CI/CD Pipelines (GitHub Actions)**: Automated testing, build, and deployment workflows ensuring rapid, reliable delivery and continuous integration.

### Extras & Advanced Tooling
- **Kafka / RabbitMQ**: Implements asynchronous event-driven communication (e.g., triggering email notifications without blocking main threads).
- **Kubernetes (K8s) Basics**: Prepared deployment structure ready for orchestration, scaling, and self-healing on cloud environments.
- **GraphQL**: Extensible API structure available for flexible data querying on the client-side.

## 🛠️ Functional Features by Role

The platform leverages **Spring Security** for fine-grained role-based access control (RBAC):

1. **ADMIN (Administration)**
   - User, class, and teacher management.
   - Comprehensive dashboard and global school statistics.
   - Financial tracking (Tuition fees).
2. **TEACHER (Professeurs)**
   - Manage classes and assignments.
   - Upload course materials (stored optimally in **MongoDB**).
   - Grade input and tracking.
3. **PARENT (Tuteurs)**
   - Real-time tracking of children's grades and assignments.
   - Payment history and fee processing.
   - Asynchronous notifications (powered by **Kafka/RabbitMQ**).
4. **STUDENT (Élèves)**
   - Read-only access to assignments, courses, and school announcements.

## 🏗️ Backend Structure (Layered Architecture)

The **Java Spring Boot** application is cleanly organized following enterprise best practices:

- `entity`: JPA Models and Enums (`User`, `Role`, `Classroom`, etc.) mapped to the SQL database.
- `repository`: `JpaRepository` interfaces for **PostgreSQL / Oracle DB** interaction.
- `service`: Business logic handling complex transactions and **Kafka** event publishing.
- `controller`: **REST API** endpoints securing routes via **Spring Security**.
- `dto`: Request and Response Data Transfer Objects to secure payload transfers and avoid exposing domain entities.
- `security`: **JWT** generation, validation, and customized filter chains.
- `exception`: Global exception handling (`@ControllerAdvice`) for standardized API error responses.

## 🐳 Running the Project Locally (DevOps Approach)

Leveraging **Docker**, spinning up this full-stack application locally is seamless, simulating a production-like environment.

1. **Clone the repository** (using **Git**)
   ```bash
   git clone https://github.com/yourusername/PrivateSchoolEservice.git
   cd PrivateSchoolEservice
   ```

2. **Start the environment** (Databases, Message Broker, Backend, Frontend)
   ```bash
   docker-compose up --build -d
   ```

This command provisions:
- The **PostgreSQL/Oracle** relational database.
- The **MongoDB** instance.
- **Kafka / Zookeeper** (or RabbitMQ) for messaging.
- The **Spring Boot** backend service.
- The **Angular/React** frontend application.

## 🔄 CI/CD Pipelines & Quality Assurance
The repository is equipped with a comprehensive `.github/workflows` configuration that:
- Runs automated tests on every push and pull request.
- Builds the **Java Spring Boot** `.jar` artifact automatically.
- Builds the **Angular/React** production assets.
- Containerizes and pushes the built **Docker** images to a container registry.

---
*This repository showcases full-stack capabilities, deep mastery of the **Java Spring Ecosystem (Boot, Security, Cloud)**, proficiency with modern frontend frameworks, and robust **DevOps / CI/CD** practices.*
