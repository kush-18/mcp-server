# HR Leave Management MCP Server

A Spring Boot-based **Model Context Protocol (MCP) Server** that provides HR leave management capabilities through MCP tools. It uses PostgreSQL to persist employee leave balances and leave applications.

The server allows AI clients to interact with HR leave management operations through standardized MCP tools.

## Tech Stack

- Java
- Spring Boot
- Spring AI
- MCP (Model Context Protocol)
- Spring Data JPA / Hibernate
- PostgreSQL
- Docker & Docker Compose
- pgAdmin

## Architecture

```text
                 AI Client
                     |
                 MCP Protocol
                     |
              MCP Server (8081)
             Spring Boot + Spring AI
                     |
                LeaveService
                     |
               Spring Data JPA
                     |
                 PostgreSQL
                     |
          +----------+-----------+
          |                      |
    leave_balances        leave_applications
```

## Features

### 1. Check Leave Balance

- Retrieve an employee's remaining casual leaves.
- Fetch leave balance using employee ID.
- Returns `0` if no balance record exists.

### 2. Apply for Leave

- Submit leave applications for employees.
- Supports different leave types.
- Calculates leave duration automatically using start and end dates.
- Validates date ranges.
- Checks available leave balance before deduction.
- Prevents applications when the employee has insufficient balance.
- Generates a unique UUID for every application.
- Stores applications with `PENDING_MANAGER_APPROVAL` status.

### 3. Database Management

- PostgreSQL for persistent storage.
- JPA/Hibernate for database operations.
- Transactional leave application processing.
- Atomic leave balance deduction to prevent concurrent over-deduction.
- pgAdmin for database administration.

## Database Schema

The application uses two tables.

### `leave_balances`

Stores employee leave balances.

| Column | Type | Description |
|---|---|---|
| `id` | BIGSERIAL | Primary key |
| `employee_id` | VARCHAR(32) | Employee ID |
| `leave_type` | VARCHAR(32) | Leave category |
| `balance_days` | INTEGER | Remaining leave days |

A unique constraint exists on `employee_id` and `leave_type`.

### `leave_applications`

Stores employee leave application records.

| Column | Type | Description |
|---|---|---|
| `application_id` | UUID | Primary key |
| `employee_id` | VARCHAR(32) | Employee ID |
| `leave_type` | VARCHAR(32) | Leave category |
| `start_date` | DATE | Leave start date |
| `end_date` | DATE | Leave end date |
| `number_of_days` | BIGINT | Total leave days |
| `reason` | VARCHAR(500) | Application reason |
| `status` | VARCHAR(32) | Application status |
| `created_at` | TIMESTAMPTZ | Creation timestamp |

## Sample Data

The database is initialized with the following employee records:

| Employee ID | Leave Type | Available Days |
|---|---|---:|
| EMP101 | CASUAL_LEAVE | 8 |
| EMP102 | CASUAL_LEAVE | 4 |
| EMP103 | CASUAL_LEAVE | 0 |

## Prerequisites

- Java
- Maven
- PostgreSQL 16+
- Docker Desktop (optional, for pgAdmin)

## Setup and Installation

### 1. Clone the Repository

```bash
git clone https://github.com/kush-18/mcp-server.git
cd mcp-server
```

### 2. Configure PostgreSQL

Create a database:

```sql
CREATE DATABASE leave_db;
```

Configure your database credentials in `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/leave_db
spring.datasource.username=postgres
spring.datasource.password=${DB_PASSWORD}

spring.jpa.hibernate.ddl-auto=validate
spring.jpa.show-sql=true
```

Set the `DB_PASSWORD` environment variable to your local PostgreSQL password before running the application.

### 3. Initialize Database

The SQL initialization script creates the required tables and inserts sample employee leave balances.

Ensure the SQL initialization script is located at:

```text
src/main/resources/schema.sql
```

Configure SQL initialization:

```properties
spring.sql.init.mode=always
```

### 4. Start pgAdmin (Optional)

Start the pgAdmin container:

```bash
docker compose up -d
```

Access pgAdmin at:

**URL:** http://localhost:5050

**Credentials:**

| Field | Value |
|---|---|
| Email | admin@admin.com |
| Password | admin |

### 5. Run the Application

Using Maven:

```bash
./mvnw spring-boot:run
```

The MCP server starts on port `8081`.

## Configuration

MCP server configuration in `application.properties`:

```properties
spring.application.name=MCPServer
server.port=8081

spring.ai.mcp.server.name=hr-leave-mcp-server
spring.ai.mcp.server.version=1.0.0
spring.ai.mcp.server.type=SYNC
spring.ai.mcp.server.protocol=STREAMABLE
spring.ai.mcp.server.annotation-scanner.enabled=true
```

## Project Structure

```text
mcp-server/
├── src/
│   └── main/
│       ├── java/org/example/mcpserver/
│       │   ├── service/
│       │   │   └── LeaveService.java
│       │   ├── repository/
│       │   │   ├── LeaveBalanceRepository.java
│       │   │   └── LeaveApplicationRepository.java
│       │   ├── entity/
│       │   │   ├── LeaveBalance.java
│       │   │   └── LeaveApplication.java
│       │   └── dto/
│       │       └── LeaveApplicationResult.java
│       └── resources/
│           ├── application.properties
│           └── schema.sql
├── compose.yaml
├── pom.xml
└── README.md
```

## Transaction Management

Leave application processing uses Spring's `@Transactional` annotation.

The application performs the following operations:

1. Validates the requested leave dates.
2. Calculates the total number of leave days.
3. Atomically deducts the requested days from the employee's balance.
4. Creates a leave application record.
5. Returns the application details.

If any operation fails, the transaction rolls back, ensuring database consistency.

## Future Improvements

- Manager approval and rejection workflows.
- Support for additional leave categories.
- Leave cancellation and balance restoration.
- Employee leave history.
- Integration with an AI-powered HR assistant.
- Authentication and role-based authorization.

---

**Built with Java, Spring Boot, Spring AI, MCP, and PostgreSQL.**
