# Scrum Management Application

A comprehensive Scrum project management system built with **Spring Boot** and **Clean Architecture** principles. This application provides a complete solution for managing projects, sprints, user stories, tasks, and team collaboration following Scrum methodology.

## 🏗️ Architecture

This application follows **Clean Architecture** principles, ensuring separation of concerns, testability, and maintainability. The architecture is organized into four main layers:

- **Web Layer**: REST controllers, DTOs, and request/response handling
- **Application Layer**: Use cases that orchestrate business logic
- **Domain Layer**: Core business entities, rules, and repository interfaces
- **Infrastructure Layer**: JPA entities, database adapters, and external services

### Architecture Diagram

![Clean Architecture - Task Module](architecture-diagram.png)

The diagram above illustrates the flow of creating a task through all layers, demonstrating how dependencies point inward and the domain layer remains independent of infrastructure details.

## 📊 Domain Models

The application's domain layer consists of core Scrum entities and their relationships:

![Domain Models Class Diagram](class-diagram.png)

### Core Entities

- **User**: System users with roles (Developer, Scrum Master, Product Owner)
- **Project**: Scrum projects with lifecycle management
- **ProjectMember**: Association between users and projects with roles
- **ProductBacklog**: Collection of epics and user stories for a project
- **Epic**: Large features that can be broken down into user stories
- **UserStory**: Features from the user's perspective with acceptance criteria
- **SprintBacklog**: Time-boxed iterations containing user stories and tasks
- **Task**: Work items that implement user stories

### History & Audit

- **TaskHistory**: Tracks all changes to tasks (created, updated, status changed, assigned)
- **UserStoryHistory**: Tracks all changes to user stories (created, updated, moved to sprint)

## 🚀 Technology Stack

- **Framework**: Spring Boot 4.0.0
- **Language**: Java 17
- **Database**: PostgreSQL
- **ORM**: Hibernate (JPA)
- **Security**: Spring Security with JWT authentication
- **API Documentation**: Swagger/OpenAPI 3
- **Mapping**: MapStruct 1.5.5
- **Build Tool**: Maven

## ✨ Features

### Project Management
- ✅ Create and manage projects with lifecycle states (Planned, Active, Completed, Cancelled)
- ✅ Automatic project member enrollment (creator becomes member)
- ✅ Project-based access control

### Product Backlog
- ✅ Manage product backlog items
- ✅ Create and link epics to user stories
- ✅ Prioritize user stories
- ✅ Track user stories with acceptance criteria

### Sprint Management
- ✅ Create and manage sprint backlogs
- ✅ Move user stories to sprints
- ✅ Sprint lifecycle management (Planned → Active → Closed)
- ✅ Burndown charts
- ✅ Sprint history tracking
- ✅ Team velocity metrics

### Task Management
- ✅ Create tasks linked to user stories
- ✅ Assign tasks to developers (Scrum Master only)
- ✅ Task status workflow (TO_DO → IN_PROGRESS → DONE)
- ✅ Task history tracking

### User & Security
- ✅ User registration and authentication (JWT)
- ✅ Role-based access control (Developer, Scrum Master, Product Owner)
- ✅ Project-level permissions
- ✅ Secure API endpoints

### Audit & History
- ✅ Complete task change history
- ✅ User story change history
- ✅ Track who made changes and when

## 📋 Prerequisites

- Java 17 or higher
- Maven 3.6+
- PostgreSQL 12+
- IDE (IntelliJ IDEA, Eclipse, or VS Code)

## 🔧 Setup Instructions

### 1. Clone the Repository

```bash
git clone <your-repository-url>
cd srum-app
```

### 2. Database Setup

Create a PostgreSQL database:

```sql
CREATE DATABASE scrumdb;
```

### 3. Configure Application

Update `src/main/resources/application.properties` with your database credentials:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/scrumdb
spring.datasource.username=your_username
spring.datasource.password=your_password
```

### 4. Build the Project

```bash
./mvnw clean install
```

### 5. Run the Application

```bash
./mvnw spring-boot:run
```

The application will start on `http://localhost:8080`

### 6. Access API Documentation

Once the application is running, access Swagger UI at:
```
http://localhost:8080/swagger-ui.html
```

## 🐳 Docker

```bash
docker compose up -d --build
```

This starts the app (port 8080) alongside a Postgres database and creates the schema automatically. Swagger/OpenAPI docs are available at `/v3/api-docs` and `/swagger-ui.html` once it's up.

Try it:

```bash
curl -X POST http://localhost:8080/auth/register -H 'Content-Type: application/json' \
  -d '{"email":"demo@example.com","password":"Passw0rd!123","firstName":"Demo","lastName":"User","role":"SCRUM_MASTER"}'
curl -X POST http://localhost:8080/auth/login -H 'Content-Type: application/json' \
  -d '{"email":"demo@example.com","password":"Passw0rd!123"}'
```

Set `JWT_SECRET` in your environment to override the demo signing key.

## 📚 API Endpoints

### Authentication
- `POST /auth/register` - Register a new user
- `POST /auth/login` - Login and get JWT token

### Projects
- `POST /projects` - Create a new project (Product Owner only)
- `GET /projects/{id}` - Get project details
- `PUT /projects/{id}` - Update project
- `DELETE /projects/{id}` - Delete project
- `GET /projects/{id}/product-backlog` - Get product backlog
- `GET /projects/{id}/sprint-backlogs` - Get sprint backlogs

### User Stories
- `POST /user-stories` - Create user story (Product Owner only)
- `GET /user-stories/{id}` - Get user story details
- `PUT /user-stories/{id}` - Update user story
- `DELETE /user-stories/{id}` - Delete user story
- `POST /user-stories/{id}/move-to-sprint` - Move to sprint backlog

### Tasks
- `POST /tasks` - Create task (Product Owner/Scrum Master)
- `GET /tasks/{id}` - Get task details
- `PUT /tasks/{id}/assign` - Assign task to developer (Scrum Master only)
- `PUT /tasks/{id}/status` - Update task status
- `GET /tasks/user-story/{userStoryId}` - Get tasks by user story

### Sprint Backlogs
- `POST /sprint-backlogs` - Create sprint backlog
- `GET /sprint-backlogs/{id}` - Get sprint details
- `POST /sprint-backlogs/{id}/start` - Start sprint
- `POST /sprint-backlogs/{id}/close` - Close sprint
- `GET /sprint-backlogs/{id}/burndown` - Get burndown chart
- `GET /sprint-backlogs/{id}/velocity` - Get velocity metrics
- `GET /sprint-backlogs/history` - Get sprint history

### History
- `GET /task-history/{taskId}` - Get task history
- `GET /user-story-history/{userStoryId}` - Get user story history

## 🏛️ Clean Architecture Principles

This project strictly adheres to Clean Architecture principles:

### Dependency Rule
- **Dependencies point inward**: Web → Application → Domain ← Infrastructure
- **Domain layer has NO dependencies** on other layers
- Infrastructure implements domain interfaces (ports)

### Layer Responsibilities

**Domain Layer** (Core Business Logic)
- Pure Java classes with no framework dependencies
- Business rules and validation
- Repository interfaces (ports)

**Application Layer** (Use Cases)
- Orchestrates business logic
- Transaction boundaries
- Calls domain layer

**Infrastructure Layer** (Technical Details)
- JPA entities and repositories
- Database adapters
- External service implementations

**Web Layer** (API)
- REST controllers
- DTOs and validation
- HTTP concerns only

## 📁 Project Structure

```
src/main/java/com/scrum/srumapp/
├── user/                    # User management module
├── project/                  # Project management module
├── projectmember/            # Project membership module
├── productbacklog/           # Product backlog module
├── epic/                     # Epic management module
├── userstory/                # User story management module
├── sprintbacklog/            # Sprint backlog module
├── task/                     # Task management module
├── taskhistory/              # Task history tracking
├── userstoryhistory/         # User story history tracking
└── shared/                   # Shared infrastructure
    ├── web/
    │   ├── exception/        # Global exception handler
    │   └── response/          # ApiResponse, ErrorResponse
    └── infrastructure/
        └── security/          # Security configuration
```

Each module follows the same structure:
```
module/
├── domain/
│   ├── model/               # Domain entities
│   ├── service/             # Domain services
│   └── *RepositoryPort.java # Repository interface
├── application/
│   └── *UseCase.java        # Use cases
├── infrastructure/
│   ├── entity/              # JPA entities
│   ├── mapper/              # MapStruct mappers
│   └── repository/          # Repository adapters
└── web/
    ├── request/             # Request DTOs
    ├── response/             # Response DTOs
    └── *RestController.java  # REST controllers
```

## 🔐 Security

- **JWT-based authentication**: Secure token-based authentication
- **Role-based access control**: Developer, Scrum Master, Product Owner roles
- **Project-level permissions**: Users can only access projects they're members of
- **Method-level security**: `@PreAuthorize` annotations for fine-grained control

## 📝 Business Rules

### Task Rules
- ✅ Task must have a title
- ✅ Task must be linked to a UserStory
- ✅ Status starts as TO_DO
- ✅ Cannot mark IN_PROGRESS without assignment
- ✅ Cannot revert to TO_DO once progressed
- ✅ Only Scrum Master can assign tasks

### User Story Rules
- ✅ Cannot mark as DONE unless all tasks are DONE
- ✅ Cannot mark as IN_PROGRESS if already DONE

### Sprint Rules
- ✅ Sprint can only start if it has user stories
- ✅ Sprint can only close if all user stories are DONE
- ✅ Sprint status: PLANNED → ACTIVE → CLOSED

### Project Rules
- ✅ Project creator is automatically added as member
- ✅ Project status: PLANNED → ACTIVE → COMPLETED/CANCELLED

## 🧪 Testing

The application includes comprehensive endpoint testing. You can test all endpoints using:

1. **Swagger UI**: Interactive API testing at `http://localhost:8080/swagger-ui.html`
2. **Postman/Insomnia**: Import the API documentation
3. **cURL**: Use the provided examples in the API documentation

## 📖 Documentation

- **API Documentation**: Available at `/swagger-ui.html` when the application is running
- **Architecture Diagram**: See `architecture-diagram.png`
- **Domain Models**: See `class-diagram.png`
- **Business Logic**: See `presentation/business-logic.md`
- **User Scenarios**: See `presentation/user-scenarios.md`

## 🤝 Contributing

This is an academic project demonstrating Clean Architecture principles and Scrum methodology implementation.

## 📄 License

This project is for educational purposes.

## 👨‍💻 Author

Built as part of an academic project demonstrating:
- Clean Architecture principles
- Spring Boot best practices
- Scrum methodology implementation
- RESTful API design
- JWT authentication and authorization

---

**Note**: This application is designed to demonstrate architectural principles and Scrum methodology. For production use, additional considerations such as comprehensive testing, error handling, logging, and monitoring should be implemented.
