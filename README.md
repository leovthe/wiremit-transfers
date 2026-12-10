# Wiremit Transfers

## 1. Project Overview

Wiremit Transfers is a money transfer management system developed using Java and Spring Boot.

The application allows users to create transfers, retrieve transfer details, cancel pending transfers, and view a customer's transfer history.

The system uses PostgreSQL as its database to store customer, recipient, and transfer information.

## 2. Technologies Used

The following technologies and tools were used to develop the application:

- Java 21
- Spring Boot
- PostgreSQL
- Spring Data JPA
- Maven
- Docker and Docker Compose
- HTML
- CSS
- JavaScript
- JUnit and Spring Boot Testing Tools

## 3. Main Features

The application provides the following functionality:

- Create a money transfer.
- Automatically calculate transfer fees.
- Retrieve a transfer using its ID.
- Cancel a pending transfer.
- View all transfers belonging to a customer.
- Filter customer transfers by status.
- Validate incoming transfer requests.
- Check API availability through a health endpoint.

## 4. Database Design

The application uses three main database tables:

### Customers

Stores customer information, including:

- First and last names.
- Email addresses.
- Phone numbers.
- National ID numbers.
- Physical addresses.
- Customer PIN hashes.

### Recipients

Stores information about people receiving money transfers, including:

- Recipient names.
- Phone numbers.
- National ID numbers.
- The customer associated with each recipient.

### Transfers

Stores information about money transfer transactions, including:

- Customer ID.
- Recipient ID.
- Transfer amount.
- Transfer fee.
- Total amount.
- Transfer status.
- Creation date.

Foreign keys establish relationships between the tables, while database constraints help maintain data consistency.

Indexes were also added to support commonly used database queries.

## 5. Backend Structure

The backend is organised into separate packages to improve code organisation, readability, and maintainability.

- **Controller:** Handles incoming HTTP requests and returns API responses.
- **Service:** Contains the application's business logic.
- **Repository:** Handles database communication through Spring Data JPA.
- **Entity:** Represents the database tables and their relationships.
- **DTO:** Defines the data accepted from requests and returned in API responses.
- **Exception:** Handles application errors and provides appropriate error responses.
- **Configuration:** Contains application configuration classes.

This layered structure separates responsibilities and makes the application easier to maintain and extend.

## 6. API Endpoints

The application exposes the following REST API endpoints.

### Health Check

- **Method:** GET
- **Endpoint:** `/health`
- **Purpose:** Checks whether the API is running.

### Create Transfer

- **Method:** POST
- **Endpoint:** `/transfers`
- **Purpose:** Creates a new money transfer.

### Retrieve Transfer

- **Method:** GET
- **Endpoint:** `/transfers/{id}`
- **Purpose:** Retrieves transfer details using the transfer ID.

### Cancel Transfer

- **Method:** PATCH
- **Endpoint:** `/transfers/{id}/cancel`
- **Purpose:** Cancels a transfer that is still pending.

### Retrieve Customer Transfers

- **Method:** GET
- **Endpoint:** `/customers/{id}/transfers`
- **Purpose:** Retrieves all transfers belonging to a particular customer.

The customer transfers endpoint also supports filtering by transfer status through an optional `status` query parameter.

## 7. How Transfer Creation Works

When a transfer request is submitted, the application performs the following operations:

1. Checks whether the customer exists.
2. Checks whether the recipient exists and belongs to the specified customer.
3. Validates the transfer amount.
4. Calculates the applicable transfer fee.
5. Calculates the total amount, including the fee.
6. Creates a new transfer with a `PENDING` status.
7. Saves the transfer in the PostgreSQL database.
8. Returns the saved transfer details in the API response.

This process ensures that the necessary validations are performed before a transfer is saved.

## 8. Transfer Cancellation

The application allows pending transfers to be cancelled.

Before processing a cancellation request, the application checks the current transfer status.

If the transfer is still `PENDING`, its status is updated to `CANCELLED`.

If the transfer has already moved to another status, the cancellation request is rejected.

## 9. SQL Queries

A separate `queries.sql` file contains the three required SQL queries.

The queries cover the following operations:

1. **Pending Transfers:** Finds pending transfers that have been waiting for more than one hour, including the associated customer and recipient names.

2. **Monthly Transfer Report:** Calculates the total transfer amounts and fees per customer for the current month.

3. **Customers Without Transfers:** Identifies customers who have never made a transfer.

All three queries were executed and tested against the PostgreSQL database.

## 10. Frontend

A simple web interface was developed using HTML, CSS, and JavaScript.

The frontend communicates with the backend API and provides the following functionality:

- Check the API status.
- Create money transfers.
- Retrieve transfer details.
- Cancel pending transfers.
- View customer transfer history.

The frontend was intentionally kept simple because most of the development effort was focused on implementing the backend functionality and meeting the core requirements of the practical.

## 11. Testing

Automated tests were implemented to verify important application functionality and business rules.

The tests cover:

- Transfer creation.
- Transfer request validation.
- Transfer fee calculation.
- Retrieving existing transfers.
- Handling missing records.
- Cancelling pending transfers.
- Retrieving customer transfer history.

To execute the automated tests, run the following command from the project directory:

```bash
.\mvnw clean test
```

## 12. Running the Application

### Prerequisites

Ensure that the following tools are installed:

- Java 21
- Docker
- Docker Compose

An IDE such as IntelliJ IDEA can also be used for development.

### Starting the Application

1. Clone the repository:

```bash
git clone <repository-url>
```

2. Navigate into the project directory:

```bash
cd wiremit-transfers
```

3. Configure the required environment variables using the provided `.env.example` file.

4. Start the application and database using Docker Compose:

```bash
docker compose up --build
```

Docker Compose starts the API and PostgreSQL database, using the configured database settings and loading the database schema and sample data.

### Accessing the Application

Once the application has started, the API is available at:

http://localhost:8080/

The health endpoint can be accessed at:

http://localhost:8080/health

### Running Tests

To run the automated tests locally, execute:

```bash
.\mvnw clean test
```

## 13. Assumptions and Additional Design Decisions

Some implementation decisions were made where the practical brief did not provide specific details.

### Transfer Amount Boundaries

I interpreted the word "between" in the practical brief as excluding the boundary values.

Based on this interpretation, I assumed that the lowest accepted whole-dollar transfer amount is USD 11 and the highest is USD 999.

Therefore:

- USD 10 is not accepted.
- USD 11 is accepted.
- USD 999 is accepted.
- USD 1,000 is not accepted.

### Fee Calculation

I implemented the transfer fee as 3% of the transfer amount, subject to a minimum fee of USD 2.00.

The application uses whichever amount is greater: the calculated 3% fee or the minimum fee.

Examples:

- A USD 20 transfer attracts a USD 2.00 fee.
- A USD 100 transfer attracts a USD 3.00 fee.
- A USD 200 transfer attracts a USD 6.00 fee.

### Additional Customer Information

I included additional customer information, such as national ID numbers and physical addresses, to allow the system to store more complete customer records.

### Recipient Information

I included recipient details such as names, phone numbers, and national ID numbers.

### Recipient Ownership

I implemented a database constraint to ensure that a transfer cannot reference a recipient belonging to a different customer.

### PIN and Confirmation Code

I included fields for a customer PIN hash and a transfer confirmation code to accommodate possible future functionality.

However, customer PIN hashing, login, and PIN verification have not yet been implemented.

Automatic confirmation code generation and payment processing have also not been implemented.

### Monthly Report

The monthly report includes transfers of all statuses because the practical brief did not specify that only particular transfer statuses should be included.

### Transfer History Ordering

Customer transfer history is ordered by creation date, with the transfer ID used as a secondary sorting value.

This provides consistent ordering when multiple transfers have the same creation timestamp.

## 14. Development Focus

I chose to focus primarily on the backend because this was where most of my development time was spent.

My main areas of focus were:

- Building REST API endpoints using Java and Spring Boot.
- Implementing the transfer business logic.
- Integrating PostgreSQL with the application.
- Designing database tables and relationships.
- Implementing request validation and error handling.
- Writing automated tests.
- Containerising the application using Docker and Docker Compose.

The frontend was kept simple to allow more time to be dedicated to backend functionality and the core requirements of the practical.

## 15. Limitations and Future Improvements

Although the core functionality has been implemented, there are several areas that could be improved in future versions:

- Implement customer registration and login.
- Implement secure PIN hashing and verification.
- Introduce authentication and authorisation.
- Integrate payment processing functionality.
- Add an endpoint for updating transfer payment status.
- Generate confirmation codes when transfers are successfully paid.
- Improve the frontend design and user experience.
- Expand automated test coverage.
- Introduce additional security measures.

## 16. Conclusion

This project provided an opportunity to apply Java, Spring Boot, and PostgreSQL to the development of a money transfer management system.

The main focus was on building a functional REST API, implementing transfer business logic, maintaining database relationships, handling application errors, and testing the system.

Docker and Docker Compose were also used to simplify application setup and database management.

Although there are areas that could be improved, the project provides a foundation for further development and demonstrates the implementation of a backend application using Java and Spring Boot.
