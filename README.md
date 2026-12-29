# Smart Resident Maintenance & Complaint Management System

A backend application built using Spring Boot to manage residential maintenance complaints efficiently. Residents can raise complaints, administrators can assign technicians, and technicians can update complaint progress.

## Technologies Used

- Java 21
- Spring Boot
- Spring Security
- JWT Authentication
- Spring Data JPA
- Hibernate
- MySQL
- Maven
- JUnit 5 & Mockito
- Swagger / OpenAPI
- Postman

## Features

- User registration and login
- JWT-based authentication
- Role-based authorization (RESIDENT, TECHNICIAN, ADMIN)
- Create, view, update and delete complaints
- Complaint categories and priority management
- Search complaints by keyword
- Filter complaints by status and category
- Pagination support
- Assign technicians to complaints
- Complaint status workflow
- Complaint image upload
- Input validation and global exception handling
- Unit testing using JUnit and Mockito
- API documentation using Swagger

## Complaint Status Workflow

`PENDING → IN_PROGRESS → RESOLVED → CLOSED`

## API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| POST | `/users/register` | Register user |
| POST | `/users/login` | User login |
| POST | `/complaints` | Create complaint |
| GET | `/complaints` | Get complaints |
| GET | `/complaints/{id}` | Get complaint by ID |
| PUT | `/complaints/{id}` | Update complaint |
| PATCH | `/complaints/{id}/status` | Update complaint status |
| DELETE | `/complaints/{id}` | Delete complaint |
| GET | `/complaints/status/{status}` | Filter by status |
| GET | `/complaints/category/{category}` | Filter by category |
| GET | `/complaints/search?keyword=water` | Search complaints |
| GET | `/complaints/page?page=0&size=5` | Paginated complaints |
| POST | `/complaints/{id}/image` | Upload complaint image |

*Note: Some endpoints require JWT authentication and appropriate roles.*

## Database Configuration

This project uses MySQL.

Configure the following environment variables before running:

- `DB_URL`
- `DB_USERNAME`
- `DB_PASSWORD`
- `JWT_SECRET`

Never commit actual database passwords or JWT secrets to GitHub.

## How to Run the Project

1. Clone the repository:

   ```bash
   git clone https://github.com/LokeshPadakandla/resident-maintenance-system.git
   ```

2. Open the project in IntelliJ IDEA.

3. Configure Java 21 and Maven.

4. Create a MySQL database named `maintenance_db`.

5. Set the required environment variables.

6. Run the application:

   ```bash
   ./mvnw spring-boot:run
   ```

   On Windows PowerShell:

   ```powershell
   .\mvnw.cmd spring-boot:run
   ```

7. Open the application:

   `http://localhost:8080`

## API Documentation

After starting the application, access Swagger UI:

`http://localhost:8080/swagger-ui/index.html`

## Testing

Unit tests are implemented using JUnit 5 and Mockito.

Run tests:

```bash
./mvnw test
```

## Future Enhancements

- React frontend integration
- Dashboard and reports
- Cloud deployment
- Additional integration testing

## Author

**Lokesh Padakandla**

Java Backend Developer | Spring Boot | REST APIs | MySQL

GitHub: https://github.com/LokeshPadakandla
