# Chore Management App - Backend

> Spring Boot REST API for office chore management

## Getting Started

### Prerequisites

- Java 17+
- Maven 3.8+
- PostgreSQL 12+

### Installation

```bash
cd backend
mvn clean install
```

### Configuration

Edit `src/main/resources/application.yml`:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/choreapp_db
    username: choreapp_user
    password: choreapp_password
  jpa:
    hibernate:
      ddl-auto: update
```

### Running the Application

#### Local Development

```bash
mvn spring-boot:run
```

Server will start on `http://localhost:8080`

#### With Docker

```bash
docker build -t choreapp-backend .
docker run -p 8080:8080 \
  -e SPRING_DATASOURCE_URL=jdbc:postgresql://postgres:5432/choreapp_db \
  -e SPRING_DATASOURCE_USERNAME=choreapp_user \
  -e SPRING_DATASOURCE_PASSWORD=choreapp_password \
  choreapp-backend
```

## Project Structure

```
src/main/java/com/choreapp/
├── ChoreManagementApplication.java  # Entry point
├── config/
│   ├── SecurityConfig.java          # Password encoding, auth
│   └── CorsConfig.java              # CORS configuration
├── controller/
│   ├── AuthController.java          # Login/Register (implied in UserController)
│   ├── UserController.java          # User endpoints
│   ├── ChoreController.java         # Chore endpoints
│   └── HealthController.java        # Health check
├── service/
│   ├── UserService.java             # User business logic
│   ├── ChoreService.java            # Chore business logic
│   ├── RecurrenceService.java       # Recurring chore logic
│   └── EmailService.java            # Email notifications
├── repository/
│   ├── UserRepository.java          # User persistence
│   └── ChoreRepository.java         # Chore persistence
├── model/
│   ├── User.java                    # User entity
│   └── Chore.java                   # Chore entity
├── dto/
│   ├── UserDTO.java                 # User data transfer
│   └── ChoreDTO.java                # Chore data transfer
├── security/
│   └── JwtTokenProvider.java        # JWT token generation & validation
└── exception/
    └── ResourceNotFoundException.java # Custom exception
```

## Key Classes

### User Entity
```java
@Entity
public class User implements UserDetails {
    Long id
    String email (unique)
    String password (hashed)
    String firstName, lastName
    UserRole role (ADMIN, MEMBER)
    Boolean active
    List<Chore> assignedChores
}
```

### Chore Entity
```java
@Entity
public class Chore {
    Long id
    String title, description
    LocalDateTime dueDateTime
    ChoreStatus status (PENDING, COMPLETED, OVERDUE)
    Priority priority (LOW, MEDIUM, HIGH)
    User assignee
    User createdBy
    RecurrenceType recurrenceType (DAILY, WEEKLY, MONTHLY, CUSTOM)
    Integer recurrenceInterval
    String recurrenceDays (for weekly: "MON,WED,FRI")
    LocalDateTime recurrenceEndDate
    Long parentChoreId (for recurring chains)
}
```

## API Endpoints

### Health Check
```
GET /api/health
```

### Authentication

**Register**
```
POST /api/users/register
Content-Type: application/json

{
  "email": "user@example.com",
  "password": "password",
  "firstName": "John",
  "lastName": "Doe",
  "role": "MEMBER"
}
```

**Login**
```
POST /api/users/login
Content-Type: application/json

{
  "email": "user@example.com",
  "password": "password"
}

Response:
{
  "token": "eyJhbGciOiJIUzUxMiJ9...",
  "user": { ...user details }
}
```

### Users

**Get All Users**
```
GET /api/users
Authorization: Bearer <token>
```

**Get Active Members**
```
GET /api/users/members/active
Authorization: Bearer <token>
```

**Get User by ID**
```
GET /api/users/{id}
Authorization: Bearer <token>
```

**Update User**
```
PUT /api/users/{id}
Authorization: Bearer <token>
Content-Type: application/json

{
  "firstName": "Jane",
  "lastName": "Smith"
}
```

**Delete User (soft delete)**
```
DELETE /api/users/{id}
Authorization: Bearer <token>
```

**Restore User**
```
POST /api/users/{id}/restore
Authorization: Bearer <token>
```

### Chores

**Create Chore**
```
POST /api/chores
Authorization: Bearer <token>
Content-Type: application/json

{
  "title": "Clean Kitchen",
  "description": "Clean counters and floors",
  "dueDateTime": "2024-01-15T14:30:00",
  "priority": "HIGH",
  "assigneeId": 2,
  "createdById": 1,
  "recurrenceType": "WEEKLY",
  "recurrenceInterval": 1,
  "recurrenceDays": "MON,WED,FRI",
  "recurrenceEndDate": null
}
```

**Get All Chores**
```
GET /api/chores
Authorization: Bearer <token>
```

**Get User's Chores**
```
GET /api/chores/user/{userId}
Authorization: Bearer <token>
```

**Get Chores for Month**
```
GET /api/chores/month/2024-01
Authorization: Bearer <token>
```

**Get User's Chores for Month**
```
GET /api/chores/user/{userId}/month/2024-01
Authorization: Bearer <token>
```

**Update Chore**
```
PUT /api/chores/{id}
Authorization: Bearer <token>
Content-Type: application/json

{
  "title": "Updated Title",
  "description": "Updated description",
  "dueDateTime": "2024-01-20T14:30:00",
  "priority": "MEDIUM",
  "status": "PENDING",
  "assigneeId": 2
}
```

**Update Chore Status**
```
PATCH /api/chores/{id}/status
Authorization: Bearer <token>
Content-Type: application/json

{
  "status": "COMPLETED"
}
```

**Delete Chore**
```
DELETE /api/chores/{id}
Authorization: Bearer <token>
```

**Delete Chore & Future Recurrences**
```
DELETE /api/chores/{id}/recursive
Authorization: Bearer <token>
```

## Database Setup

### Create Database

```sql
CREATE DATABASE choreapp_db;
CREATE USER choreapp_user WITH PASSWORD 'choreapp_password';
GRANT ALL PRIVILEGES ON DATABASE choreapp_db TO choreapp_user;
```

Tables are auto-created by Hibernate on first run (if `ddl-auto: update`).

## JWT Authentication

1. **Token Generation**: Issued on login, valid for 24 hours (configurable)
2. **Token Storage**: Client stores in localStorage
3. **Token Usage**: Include in `Authorization: Bearer <token>` header
4. **Token Validation**: Server validates signature and expiration

### Generate Custom JWT Secret

```bash
java -cp ".:target/*" com.choreapp.security.JwtTokenProvider
```

Or use OpenSSL:
```bash
openssl rand -base64 32
```

## Scheduled Tasks

### Update Overdue Chores
- Runs hourly: `:0 * * * *`
- Checks pending chores, marks as OVERDUE if past due date

### Recurring Chore Generation
- Runs when parent chore is marked COMPLETED
- Creates next occurrence based on recurrence rules
- Stops if recurrence end date is passed

## Email Configuration

Edit `application.yml`:

```yaml
spring:
  mail:
    host: smtp.gmail.com
    port: 587
    username: your-email@gmail.com
    password: your-app-password
    properties:
      mail:
        smtp:
          auth: true
          starttls:
            enable: true
            required: true
```

For Gmail:
1. Enable 2FA
2. Generate App Password
3. Use App Password in config

## Error Handling

Common error responses:

```json
{
  "error": "Invalid credentials",
  "timestamp": "2024-01-10T10:30:00",
  "status": 401
}
```

## Testing

Run tests:
```bash
mvn test
```

## Building for Production

```bash
mvn clean package -DskipTests
java -jar target/chore-management-backend-1.0.0.jar
```

## Docker Build

```bash
docker build -t choreapp-backend:1.0.0 .
docker run -p 8080:8080 \
  -e JWT_SECRET=your-secret \
  -e SPRING_DATASOURCE_URL=jdbc:postgresql://db:5432/choreapp \
  -e SPRING_DATASOURCE_USERNAME=user \
  -e SPRING_DATASOURCE_PASSWORD=pass \
  choreapp-backend:1.0.0
```

## Environment Variables

- `JWT_SECRET` - JWT signing key
- `JWT_EXPIRATION` - Token expiration (ms, default: 86400000 = 24h)
- `SPRING_DATASOURCE_URL` - Database URL
- `SPRING_DATASOURCE_USERNAME` - DB username
- `SPRING_DATASOURCE_PASSWORD` - DB password
- `MAIL_HOST` - SMTP host
- `MAIL_PORT` - SMTP port
- `MAIL_USERNAME` - SMTP username
- `MAIL_PASSWORD` - SMTP password

## Troubleshooting

### Port 8080 already in use
```bash
lsof -i :8080
kill -9 <PID>
```

### Database connection error
- Check PostgreSQL is running
- Verify credentials in application.yml
- Ensure database exists

### JWT token invalid
- Verify JWT_SECRET matches between instances
- Check token hasn't expired
- Ensure header format: `Authorization: Bearer <token>`

## Performance Considerations

- Indexes on `users.email`, `chores.assignee_id`, `chores.dueDateTime`
- Pagination for large chore lists (not yet implemented)
- Async email sending to avoid blocking requests
- Scheduled task for overdue chore updates

## Security

- ✅ Passwords hashed with BCrypt
- ✅ JWT token validation
- ✅ CORS configured
- ✅ SQL injection prevention (JPA parameterized queries)
- ✅ Soft delete for users (never delete data)
- ⚠️ TODO: Rate limiting
- ⚠️ TODO: API key authentication for integrations

## Dependencies

- Spring Boot 3.2.1
- Spring Security
- Spring Data JPA
- PostgreSQL driver
- JWT (jjwt 0.12.3)
- Lombok
- Jackson (JSON serialization)

## License

MIT

---

**Built with Spring Boot for robust API development**
