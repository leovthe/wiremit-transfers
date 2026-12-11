# Wiremit Transfers

## 1. Project Overview

Wiremit Transfers is a money transfer management system developed using Java 21, Spring Boot and PostgreSQL.

The application allows users to create, retrieve and cancel transfers, calculate transaction fees, and view customer transfer history.

## 2. Technologies Used

- Java 21
- Spring Boot
- PostgreSQL
- Spring Data JPA
- Maven
- Docker and Docker Compose
- HTML, CSS and JavaScript
- JUnit and Spring Boot Test

## 3. Main Features

- Create money transfers.
- Automatically calculate transfer fees.
- Retrieve individual transfers.
- Cancel pending transfers.
- View customer transfer history.
- Filter transfers by status.
- Validate transfer requests and input data.
- Check API health.

## 4. Database Design

The application uses PostgreSQL with three main entities:

- **Customers:** Stores customer information.
- **Recipients:** Stores recipient information associated with customers.
- **Transfers:** Stores transaction details, amounts, fees and transfer statuses.

Relationships and database constraints help maintain data integrity.

## 5. Project Structure

The backend follows a layered architecture:

- **Controller:** Handles HTTP requests and responses.
- **Service:** Contains application business logic.
- **Repository:** Handles database operations.
- **Entity:** Represents database tables.
- **DTO:** Transfers data between the client and API.
- **Exception:** Handles application errors.
- **Configuration:** Contains application configuration.

The frontend consists of HTML, CSS and JavaScript files.

## 6. API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| GET | `/health` | Checks API health |
| POST | `/transfers` | Creates a transfer |
| GET | `/transfers/{id}` | Retrieves a transfer |
| PATCH | `/transfers/{id}/cancel` | Cancels a pending transfer |
| GET | `/customers/{id}/transfers` | Retrieves customer transfers |

The customer transfer history endpoint also supports filtering by transfer status.

## 7. Transfer Processing

When a transfer is created, the application:

1. Checks whether the customer exists.
2. Checks whether the recipient exists and belongs to the customer.
3. Validates the transfer amount.
4. Calculates the transfer fee.
5. Calculates the total amount.
6. Sets the initial transfer status to `PENDING`.
7. Saves the transfer to the database.

Only pending transfers can be cancelled.

## 8. Fee Calculation

The application uses the following fee rules:

- Transfer fee: 3% of the transfer amount.
- Minimum fee: USD 2.00.
- The minimum accepted transfer amount is USD 11.
- The maximum accepted transfer amount is USD 999.

The amount boundaries are exclusive: amounts of USD 10 and USD 1,000 are not accepted.

Examples:

| Transfer Amount | Fee |
|---:|---:|
| USD 20.00 | USD 2.00 |
| USD 100.00 | USD 3.00 |
| USD 200.00 | USD 6.00 |
| USD 999.00 | USD 29.97 |

## 9. SQL Queries

The project includes three SQL queries covering:

- Pending transfers that have been pending for more than one hour.
- Monthly transfer reports.
- Customers who have not made any transfers.

All three queries were tested against the PostgreSQL database.

## 10. Frontend

A simple frontend was developed using HTML, CSS and JavaScript.

It provides functionality for:

- Checking API health.
- Creating transfers.
- Retrieving transfers.
- Cancelling pending transfers.
- Viewing customer transfer history.

## 11. Running the Application

### Prerequisites

- Java 21
- Docker
- Docker Compose

### Start the application

Clone the repository:

```bash
git clone <repository-url>
```

Navigate to the Spring Boot project directory:

```bash
cd wiremit-transfers/wiremit-transfers
```

Configure your environment variables using `.env.example` as a reference. Then start the application:

```bash
docker compose up --build
```

The API will be available at:

```text
http://localhost:8080
```

Health check:

```text
http://localhost:8080/health
```

## 12. Running Tests

From the Spring Boot project directory, run:

**Windows PowerShell:**

```powershell
.\mvnw.cmd clean test
```

**Linux/macOS:**

```bash
./mvnw clean test
```

The automated tests cover fee calculations, transfer creation, input validation, transfer retrieval, cancellation and customer transfer history.

## 13. Continuous Integration

GitHub Actions is configured to run the automated tests whenever code is pushed to the `master` branch or a pull request targets `master`.

The workflow:

1. Checks out the repository.
2. Sets up Java 21.
3. Starts a PostgreSQL database.
4. Configures database environment variables.
5. Initializes the database schema.
6. Runs the Maven test suite.

This helps identify errors and prevent changes from breaking existing functionality.

## 14. Assumptions and Design Decisions

- Transfer amounts must be greater than USD 10 and less than USD 1,000.
- A minimum transaction fee of USD 2.00 applies.
- The transaction fee is calculated at 3%.
- A recipient must belong to the customer initiating the transfer.
- Newly created transfers have a `PENDING` status.
- Only pending transfers can be cancelled.
- Transfer history includes all statuses and is ordered by creation date.

Additional fields, including PIN hash and confirmation code, were included in the data model. Full PIN verification, confirmation code processing and actual payment processing were outside the implemented scope.

## 15. Limitations and Future Improvements

Possible improvements when given more time include:

- Implementing customer registration and authentication.
- Adding PIN hashing and verification.
- Integrating an actual payment processing service.
- Implementing confirmation code generation and verification.
- Improving frontend design and user experience.
- Expanding automated test coverage.
- Adding stronger security measures.

## 16. Conclusion

Wiremit Transfers demonstrates a basic money transfer management system with REST API development, database integration, transaction fee calculation, validation, automated testing, Docker deployment and continuous integration.
