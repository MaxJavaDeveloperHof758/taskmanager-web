Task Manager REST API

Project Description

This is a training project that implements a RESTful API for task management. 
The project demonstrates backend development skills in Java using a multi-module architecture, 
database interaction, and comprehensive testing.

Key Features:
- Full CRUD operations for tasks (Create, Read, Update, Delete).
- Task completion status management.
- Input data validation (e.g., email format).
- Integration tests with a real database using Testcontainers.

 🛠️ Technology Stack

- Java 17 — core language.
- Maven — build automation and dependency management.
- PostgreSQL — relational database.
- JDBC + HikariCP — database access and connection pooling.
- Servlets (Jakarta EE) — HTTP request handling (REST API).
- Jackson — JSON serialization/deserialization.
- JUnit 5 + Mockito — unit testing.
- Testcontainers — integration testing with real database containers.

 📁 Project Structure (Maven Multi-Module)

The project is organized into the following modules:

*   `taskmanager-core` — domain models (Task, Priority), DTOs, and custom exceptions.
*   `taskmanager-dao` — data access layer (repositories, JDBC implementation).
*   `taskmanager-service` — business logic layer (service classes).
*   `taskmanager-web` — web layer (Servlets, REST endpoints).

 🚀 Build and Run

 1. Prerequisites
- JDK 17 or higher installed.
- Apache Maven installed.
- Docker installed and running (for integration tests).

 2. Build the Project
```bash
mvn clean package
3. Run Locally

Ensure PostgreSQL is running locally.
Create a database (e.g., taskmanager_db).
Configure database credentials in datasource.properties (located in the dao module resources).
Deploy the taskmanager-web module to a servlet container (e.g., Apache Tomcat 10+).
The API will be available at: http://localhost:8080/api/tasks
📝 API Endpoints

Method	Endpoint	Description
GET	/api/tasks	Retrieve all tasks
GET	/api/tasks/{id}	Retrieve a task by ID
POST	/api/tasks	Create a new task
PUT	/api/tasks/{id}	Update an existing task
PATCH	/api/tasks/{id}/complete	Mark a task as completed
DELETE	/api/tasks/{id}	Delete a task
Example: Create a Task

http
POST http://localhost:8080/api/tasks
Content-Type: application/json

{
    "title": "Write integration tests",
    "description": "Cover the repository layer with tests",
    "dueDate": "2025-12-31",
    "priority": "HIGH",
    "reminder": "2025-12-20T10:00:00",
    "assigneeEmail": "developer@example.com"
}
Response:

json
{
    "id": 42,
    "title": "Write integration tests",
    "description": "Cover the repository layer with tests",
    "dueDate": "2025-12-31",
    "priority": "HIGH",
    "isCompleted": false,
    "reminder": "2025-12-20T10:00:00",
    "assigneeEmail": "developer@example.com",
    "reminderSent": false
}
🧪 Testing

Run all tests with:

bash
mvn test
Unit Tests: Use Mockito to mock dependencies and verify business logic.
Integration Tests: Use Testcontainers to spin up a real PostgreSQL container, ensuring database interactions work correctly.
🤝 Contributing

This is a personal educational project, so contributions are not currently being accepted. However, feedback and suggestions are always welcome!
