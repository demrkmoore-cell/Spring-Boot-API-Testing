# Spring Boot API Testing

A Java-based REST API project built with Spring Boot 4, featuring CRUD operations, request validation, and automated controller and integration testing.

This project demonstrates REST API development and quality assurance practices, including positive testing, negative testing, HTTP status code verification, and request validation.

## Technology Stack

- Java 17
- Spring Boot 4.0.10
- Spring MVC
- Jakarta Bean Validation
- Maven
- JUnit 5
- Spring Boot Test
- MockMvc
- Java HTTP Client
- Embedded Apache Tomcat

## Features

- Create, retrieve, update, and delete tasks.
- RESTful API endpoints using HTTP methods.
- Automatic task ID generation.
- Request validation using Jakarta Bean Validation.
- Appropriate HTTP response codes.
- Handling of requests for nonexistent tasks.
- Automated controller tests.
- HTTP integration tests using a running Spring Boot application.

## API Endpoints

Base path: `/api/tasks`

| HTTP Method | Endpoint | Description | Success Status |
|---|---|---|---|
| GET | `/api/tasks` | Retrieve all tasks | 200 OK |
| GET | `/api/tasks/{id}` | Retrieve a task by ID | 200 OK |
| POST | `/api/tasks` | Create a task | 201 Created |
| PUT | `/api/tasks/{id}` | Update a task | 200 OK |
| DELETE | `/api/tasks/{id}` | Delete a task | 204 No Content |

Requests for nonexistent task IDs return `404 Not Found`.

## Request Validation

The API validates incoming task requests:

| Field | Validation |
|---|---|
| title | Required and cannot be blank |
| title | Maximum 100 characters |
| description | Maximum 500 characters |
| completed | Boolean value |

Invalid requests are rejected with HTTP `400 Bad Request`.

## Example Request

Create a task:

```json
{
  "title": "Test Spring Boot API",
  "description": "Verify REST API functionality and validation.",
  "completed": false
}
```

Example cURL request:

```bash
curl -i -X POST http://localhost:8080/api/tasks \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Test Spring Boot API",
    "description": "Verify REST API functionality and validation.",
    "completed": false
  }'
```

Retrieve all tasks:

```bash
curl -i http://localhost:8080/api/tasks
```

Retrieve a task by ID:

```bash
curl -i http://localhost:8080/api/tasks/1
```

Update a task:

```bash
curl -i -X PUT http://localhost:8080/api/tasks/1 \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Updated API testing task",
    "description": "Verify update functionality.",
    "completed": true
  }'
```

Delete a task:

```bash
curl -i -X DELETE http://localhost:8080/api/tasks/1
```

## Automated Testing

The project includes three test classes:

### Controller Tests

`TaskControllerTests.java`

Six tests covering controller behavior, including:

- Retrieving all tasks.
- Creating a task.
- Handling nonexistent task IDs.
- Rejecting blank titles.
- Rejecting titles exceeding 100 characters.
- Rejecting descriptions exceeding 500 characters.

These tests use Spring MVC test support and a mocked service.

### Integration Tests

`TaskApiIntegrationTests.java`

Ten tests exercising HTTP requests against an actual Spring Boot application running with embedded Tomcat on a random port.

Coverage includes:

- Task creation and retrieval.
- Task updates and deletion.
- Not-found responses.
- Blank title validation.
- Oversized title and description validation.

### Application Context Test

`SpringBootApiTestingApplicationTests.java`

One test verifying that the Spring application context loads successfully.

## Test Results

Latest verified execution:

```text
Tests run: 17
Failures: 0
Errors: 0
Skipped: 0

BUILD SUCCESS
```

Run the complete automated test suite:

```bash
./mvnw clean test
```

## Running the Application

Start the application:

```bash
./mvnw spring-boot:run
```

The API is available at:

```text
http://localhost:8080/api/tasks
```

Stop the application with `Ctrl+C`.

## Project Structure

```text
Spring-Boot-API-Testing/
├── src/
│   ├── main/
│   │   ├── java/com/demrkmoore/apitesting/
│   │   │   ├── controller/
│   │   │   │   └── TaskController.java
│   │   │   ├── dto/
│   │   │   │   └── TaskRequest.java
│   │   │   ├── model/
│   │   │   │   └── Task.java
│   │   │   ├── service/
│   │   │   │   └── TaskService.java
│   │   │   └── SpringBootApiTestingApplication.java
│   │   └── resources/
│   │       └── application.properties
│   └── test/
│       └── java/com/demrkmoore/apitesting/
│           ├── controller/
│           │   └── TaskControllerTests.java
│           ├── SpringBootApiTestingApplicationTests.java
│           └── TaskApiIntegrationTests.java
├── pom.xml
├── mvnw
└── README.md
```

## Storage Note

This project uses an in-memory `ConcurrentHashMap` to store task data. No database or persistent storage is configured. All task data is cleared when the application stops or restarts.

## Project Goals

This project demonstrates practical experience with:

- Java and Spring Boot REST API development.
- HTTP methods and status code verification.
- Positive and negative API testing.
- Request validation and input-length limit testing.
- Controller testing with mocked dependencies.
- Integration testing against a running web application.
- Maven-based automated test execution.
