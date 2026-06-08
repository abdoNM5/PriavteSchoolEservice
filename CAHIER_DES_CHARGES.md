# 🏫 Cahier des Charges : Plateforme de Gestion d'École Privée

> [!NOTE]  
> Ce document définit les spécifications fonctionnelles et techniques pour le projet **Ecole Privée Management Platform**, conçu pour résoudre les problèmes de communication et de gestion dans les écoles privées marocaines.

## 1. Contexte et Problématique
Au Maroc, de nombreuses écoles privées s'appuient encore sur des méthodes informelles (comme les groupes WhatsApp) pour communiquer avec les parents, partager les devoirs ou informer sur les notes. Cela entraîne une perte d'information, un manque de professionnalisme, et une difficulté de suivi pour les parents comme pour l'administration.

**L'objectif de ce projet** est de centraliser et professionnaliser la gestion scolaire à travers une plateforme sécurisée, basée sur des rôles, permettant une gestion transparente des frais, des notes, des cours et des annonces.

## 2. Acteurs du Système (Rôles)
Le système gère l'authentification et l'autorisation via **Spring Security et JWT**, avec quatre rôles principaux :

1. **ADMIN** : L'administration de l'école (Directeur, Secrétariat).
2. **TEACHER** : Les professeurs.
3. **PARENT** : Les tuteurs légaux des élèves.
4. **STUDENT** : Les élèves (accès en lecture seule principalement).

## 3. Besoins Fonctionnels

### 3.1. Espace Administration (ADMIN)
- Gérer les utilisateurs (création des comptes Professeurs, Parents, et Élèves).
- Gérer les classes, les matières et l'affectation des professeurs.
- Gérer le rattachement des élèves à leurs parents.
- Suivre les paiements des frais de scolarité.
- Tableau de bord global (statistiques de l'école).

### 3.2. Espace Professeur (TEACHER)
- Consulter la liste des élèves par classe.
- Saisir et modifier les notes des élèves.
- **Déposer des supports de cours** et publier des devoirs (Assignments).
- **Publier des annonces / news** pour leurs classes.

### 3.3. Espace Parent (PARENT)
- Consulter le profil et les classes de ses enfants.
- Suivre les notes et les bulletins de ses enfants en temps réel.
- Consulter les devoirs à faire.
- Payer les frais de scolarité et consulter l'historique de paiement.
- Recevoir des notifications par email (ex: nouveau devoir, retard de paiement).

### 3.4. Espace Élève (STUDENT)
> [!NOTE]
> L'élève agit principalement en tant qu'observateur (Watcher) des événements de sa classe.

- Consulter les supports de cours déposés par les professeurs.
- Suivre les dernières annonces et actualités (News) de l'école ou de ses professeurs.
- Consulter ses devoirs et ses notes (lecture seule).

## 4. Besoins Non-Fonctionnels
- **Sécurité** : Authentification stateless avec tokens JWT. Mots de passe hashés (BCrypt).
- **Disponibilité & Déploiement** : L'application doit être conteneurisée (Docker) pour faciliter son déploiement et son intégration continue (CI/CD).
- **Performance** : Temps de réponse des API REST inférieur à 200ms.
- **Architecture** : Architecture orientée microservices (via Spring Cloud) ou monolithe modulaire préparé pour la scalabilité.

## 5. Stack Technique
- **Backend** : Java 17+, Spring Boot 3, Spring Security (JWT), Spring Data JPA, Spring Mail.
- **Frontend** : React.js (ou Angular) avec un state management moderne.
- **Base de Données** : PostgreSQL (Primaire) + MongoDB (Optionnel pour les documents/cours).
- **DevOps** : Docker & Docker Compose, GitHub Actions, Kafka/RabbitMQ (Extra pour notifications asynchrones).

## 6. Architecture Logicielle (Backend Spring Boot)
L'application backend adoptera une **Layered Architecture** (Architecture en couches), un standard de l'industrie pour les API Spring Boot. Voici la structure des packages et les fichiers attendus :

### `ma.ecole.api.entity` (Modèles de données JPA)
- `User.java` (Classe de base pour l'authentification)
- `Role.java` (Enum : ADMIN, TEACHER, PARENT, STUDENT)
- `Student.java` (Hérite/Lié à User)
- `Parent.java` (Hérite/Lié à User)
- `Teacher.java` (Hérite/Lié à User)
- `Classroom.java` (Gestion des classes)
- `Course.java` (Supports de cours déposés par les profs)
- `Assignment.java` (Devoirs)
- `Announcement.java` (News / Actualités)
- `Grade.java` (Notes)
- `Payment.java` (Paiements des parents)

### `ma.ecole.api.repository` (Couche Accès aux Données)
*Interfaces étendant `JpaRepository` pour les opérations CRUD et requêtes SQL personnalisées.*
- `UserRepository.java`, `StudentRepository.java`, `ParentRepository.java`, `TeacherRepository.java`
- `CourseRepository.java`
- `AnnouncementRepository.java`
- `PaymentRepository.java`

### `ma.ecole.api.service` (Couche Logique Métier)
*Contient l'intelligence de l'application, gère les transactions et lie les repositories aux contrôleurs.*
- `AuthService.java` (Création de compte, génération JWT)
- `StudentService.java` (Logique de récupération des cours/news pour l'élève)
- `TeacherService.java` (Création de cours, annonces, attribution de notes)
- `ParentService.java` (Historique des paiements, suivi des enfants)
- `AdminService.java` (Statistiques, création des classes)
- `EmailNotificationService.java` (Intégration Kafka / Spring Mail)

### `ma.ecole.api.controller` (Couche API REST)
*Expose les endpoints HTTP pour le frontend.*
- `AuthController.java` (`POST /api/v1/auth/login`)
- `AdminController.java` (`/api/v1/admin/*`)
- `TeacherController.java` (`/api/v1/teacher/*`)
- `ParentController.java` (`/api/v1/parent/*`)
- `StudentController.java` (`GET /api/v1/student/courses`, `GET /api/v1/student/news`)

### `ma.ecole.api.dto` (Data Transfer Objects)
*Sécurise et formate les données entrant et sortant des API (évite d'exposer directement les entités).*
- **Request DTOs** : `LoginRequest.java`, `CreateCourseRequest.java`, `PaymentRequest.java`
- **Response DTOs** : `JwtResponse.java`, `CourseResponse.java`, `AnnouncementResponse.java`, `StudentProfileDTO.java`

### `ma.ecole.api.security` (Configuration de Sécurité)
- `SecurityConfig.java` (Configuration des routes et des filtres CORS/CSRF)
- `JwtAuthenticationFilter.java` (Filtre interceptant chaque requête pour valider le token)
- `JwtTokenProvider.java` (Génération et validation du token JWT)
- `CustomUserDetailsService.java` (Chargement de l'utilisateur depuis la base pour la sécurité)

### `ma.ecole.api.exception` (Gestion Globale des Erreurs)
- `GlobalExceptionHandler.java` (Utilisation de `@ControllerAdvice` pour formater les erreurs JSON)
- `ResourceNotFoundException.java`
- `UnauthorizedException.java`

## 7. Diagramme des Cas d'Utilisation

```mermaid
usecaseDiagram
    actor Admin
    actor Teacher
    actor Parent
    actor Student

    package "Ecole Privee API" {
        usecase "Gérer Utilisateurs" as UC1
        usecase "Gérer Classes" as UC2
        usecase "Suivre Paiements" as UC3
        
        usecase "Saisir Notes" as UC4
        usecase "Publier Devoirs" as UC5
        usecase "Déposer Cours" as UC10
        usecase "Publier Annonces (News)" as UC11
        
        usecase "Consulter Notes" as UC6
        usecase "Consulter Devoirs" as UC7
        usecase "Payer Frais" as UC8
        
        usecase "Consulter Cours" as UC12
        usecase "Consulter Annonces" as UC13
        
        usecase "Recevoir Email (Notif)" as UC9
    }

    Admin --> UC1
    Admin --> UC2
    Admin --> UC3
    
    Teacher --> UC4
    Teacher --> UC5
    Teacher --> UC10
    Teacher --> UC11
    
    Parent --> UC6
    Parent --> UC7
    Parent --> UC8
    Parent --> UC9
    
    Student --> UC6
    Student --> UC7
    Student --> UC12
    Student --> UC13
```
