
# Chubb Policy Management BFF Service

## 1. Project Overview

Policy Management BFF (Backend for Frontend) is a Spring Boot REST API developed for managing insurance policies.

The application provides APIs to retrieve policies, search and filter policies, flag policies for review, and retrieve policy summary information.

## 2. Technology Stack

- Java 17
- Spring Boot 3.5.7
- Spring Data JPA
- PostgreSQL
- Flyway Database Migration
- Maven
- OpenAPI 3.0.3
- Swagger UI
- Spring Boot Actuator
- JUnit 5 and Mockito
- Apache JMeter

## 3. Features

- Retrieve policies with pagination and sorting.
- Filter policies by status, line of business, region, and effective date.
- Search policies by policy number, policyholder name, and underwriter.
- Retrieve policy details using policy UUID.
- Bulk flag policies for review.
- Retrieve policy summary.
- Global exception handling.
- Database migration using Flyway.
- Health monitoring using Spring Boot Actuator.

## 4. Database Configuration

Database: PostgreSQL

Database name: policy_management

Default local connection:

- Host: localhost
- Port: 5432
- Database: policy_management

Configure database credentials using environment variables:

- DB_URL
- DB_USERNAME
- DB_PASSWORD

Example:

```yaml
spring:
  datasource:
    url: ${DB_URL:jdbc:postgresql://localhost:5432/policy_management}
    username: ${DB_USERNAME:postgres}
    password: ${DB_PASSWORD:your_password}
    driver-class-name: org.postgresql.Driver
```

## 5. Database Migration

Flyway manages database schema and seed data.

Migration scripts:

- V1: Creates the policies table and indexes.
- V2: Inserts 250 sample policy records.

Migrations execute automatically when the application starts.

## 6. Build the Application

Run:

```bash
mvn clean install
```

## 7. Run the Application

Run:

```bash
mvn spring-boot:run
```

Application URL:

http://localhost:8080

## 8. Swagger API Documentation

Swagger UI:

http://localhost:8080/swagger-ui/index.html

OpenAPI specification:

http://localhost:8080/v3/api-docs

## 9. REST API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| GET | /api/v1/policies | Retrieve policies |
| GET | /api/v1/policies/{id} | Retrieve policy by UUID |
| PATCH | /api/v1/policies/flag | Bulk flag policies |
| GET | /api/v1/policies/summary | Retrieve policy summary |

### Pagination Example

```http
GET /api/v1/policies?page=0&size=20
```

### Search Example

```http
GET /api/v1/policies?search=John
```

### Filter Example

```http
GET /api/v1/policies?status=Active&lineOfBusiness=Property
```

## 10. Health Check

Spring Boot Actuator health endpoint:

http://localhost:8080/actuator/health

## 11. Testing

The project includes:

- Unit tests using JUnit 5 and Mockito.
- Integration tests using Spring Boot Test and MockMvc.

Run all tests:

```bash
mvn test
```

Build and execute tests:

```bash
mvn clean install
```

## 12. Performance Testing

Performance testing was performed using Apache JMeter.

Test configuration:

- Concurrent users: 50
- Ramp-up period: 10 seconds
- Loop count: 5
- Total requests: 250

Recorded test results:

- Average response time: 5 ms
- 95th percentile response time: 9 ms
- Error rate: 0%

The observed p95 response time was below the assessment target of 300 ms in the local test environment.

## 13. Future Enhancements

- Redis caching for frequently accessed policy data.
- Additional performance and load testing.
- Production deployment and monitoring.
