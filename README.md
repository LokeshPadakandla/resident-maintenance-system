# Smart Resident Maintenance & Complaint Management System

A full-stack Resident Maintenance and Complaint Management System built using **Java, Spring Boot, React, and MySQL**.

The application helps residential communities manage maintenance complaints efficiently. Residents can raise complaints, administrators can manage users and assign technicians, and technicians can track and update complaint progress.

## Technologies Used

### Backend
- Java 21
- Spring Boot
- Spring Security
- JWT Authentication
- Spring Data JPA
- Hibernate
- MySQL
- Maven

### Frontend
- React
- JavaScript
- HTML
- CSS

### Testing & API Documentation
- JUnit 5
- Mockito
- Spring Boot Test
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
- Role-based frontend interface
- Unit and controller testing using JUnit and Mockito
- API documentation using Swagger

## Complaint Status Workflow

`PENDING → IN_PROGRESS → RESOLVED → CLOSED`

## API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| POST | `/users/register` | Register user |
| POST | `/users/login` | User login |
| GET | `/users` | Get registered users |
| GET | `/users/technicians` | Get technicians |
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

**Note:** Some endpoints require JWT authentication and appropriate user roles.

## Database Configuration

This project uses MySQL.

Create a database named:

`maintenance_db`

Configure the following environment variables:

- `DB_URL`
- `DB_USERNAME`
- `DB_PASSWORD`
- `JWT_SECRET`

Never commit actual database credentials or JWT secrets to GitHub.

## How to Run the Backend

1. Clone the repository:

```bash
git clone https://github.com/LokeshPadakandla/resident-maintenance-system.git
```

2. Open the project in IntelliJ IDEA.

3. Configure Java 21 and Maven.

4. Create the MySQL database `maintenance_db`.

5. Configure the required environment variables.

6. Run the application on Windows PowerShell:

```powershell
.\mvnw.cmd spring-boot:run
```

7. Backend runs at:

`http://localhost:8080`

## API Documentation

After starting the backend, access Swagger UI:

http://localhost:8080/swagger-ui/index.html

## Testing

Unit and controller tests are implemented using JUnit 5, Mockito, and Spring Boot Test.

Run all tests:

```powershell
.\mvnw.cmd test
```

**Test Results:**
- Total tests: 31
- Passed: 31
- Failed: 0
- Errors: 0

## Future Enhancements

- Cloud deployment
- Dashboard and reporting improvements
- Additional integration testing

## Author

**Lokesh Padakandla**

Java Backend Developer | Spring Boot | React | REST APIs | MySQL

GitHub: https://github.com/LokeshPadakandla