# Chore Management App

A modern office chore management application built with React and Spring Boot.

## 🎯 Features

- **📅 Calendar View**: Month view (Outlook-style) to visualize all chores
- **✅ Chore Management**: Create, edit, delete, and mark chores as complete
- **🔄 Recurring Chores**: Set up daily, weekly, monthly, or custom recurrence
- **👥 Team Management**: Assign chores to team members, manage team users (admin only)
- **🔐 Authentication**: Email/password login with JWT tokens
- **📋 List & Calendar Views**: Switch between list and calendar view modes
- **⚡ Real-time Updates**: See chore status changes immediately
- **🎨 Responsive Design**: Works on desktop and mobile devices

## 🏗️ Architecture

- **Frontend**: React 18 with React Router
- **Backend**: Spring Boot 3.2 with Spring Data JPA
- **Database**: PostgreSQL
- **Authentication**: JWT (JSON Web Tokens)
- **Email**: SMTP for notifications
- **Deployment**: Docker & Docker Compose

## 📦 Tech Stack

### Backend
- Spring Boot 3.2
- Spring Security
- Spring Data JPA
- PostgreSQL
- JWT (jjwt)
- Lombok
- Maven

### Frontend
- React 18
- React Router 6
- Axios
- Date-fns
- Lucide React Icons

## 🚀 Quick Start

### Prerequisites
- Docker & Docker Compose
- Or: Java 17, Maven, Node.js 14+, PostgreSQL

### Run with Docker Compose

```bash
cd /Users/jagadeeshkonduru/eclipse-workspace/chore-management-app
docker-compose up --build
```

Access the app at:
- **Frontend**: http://localhost:3000
- **Backend API**: http://localhost:8080/api
- **Database**: localhost:5432

### Default Test Users
(Will be created on first run - create through registration)

## 📁 Project Structure

```
chore-management-app/
├── backend/
│   ├── src/main/java/com/choreapp/
│   │   ├── config/          # Configuration classes
│   │   ├── controller/      # REST controllers
│   │   ├── service/         # Business logic
│   │   ├── repository/      # Database access
│   │   ├── model/           # Entity classes
│   │   ├── dto/             # Data transfer objects
│   │   ├── security/        # JWT & security
│   │   └── exception/       # Custom exceptions
│   ├── src/main/resources/
│   │   └── application.yml  # Spring configuration
│   ├── pom.xml              # Maven dependencies
│   └── Dockerfile
├── frontend/
│   ├── src/
│   │   ├── components/      # Reusable components
│   │   ├── pages/           # Page components
│   │   ├── services/        # API client
│   │   ├── styles/          # CSS files
│   │   ├── App.js           # Main app component
│   │   └── index.js         # Entry point
│   ├── public/
│   ├── package.json
│   ├── Dockerfile
│   └── nginx.conf
└── docker-compose.yml       # Local development setup

```

## 🔑 Key Models

### User
- Email (unique)
- Password (hashed)
- First & Last Name
- Role (ADMIN / MEMBER)
- Active status

### Chore
- Title & Description
- Due Date & Time
- Priority (LOW / MEDIUM / HIGH)
- Status (PENDING / COMPLETED / OVERDUE)
- Assigned To (User)
- Created By (User)
- Recurrence (Type, Interval, Days, End Date)

## 🔄 API Endpoints

### Authentication
- `POST /api/users/register` - Register new user
- `POST /api/users/login` - Login user

### Users (Admin only for most)
- `GET /api/users` - Get all users
- `GET /api/users/{id}` - Get user by ID
- `GET /api/users/members/active` - Get active members
- `PUT /api/users/{id}` - Update user
- `DELETE /api/users/{id}` - Soft delete user
- `POST /api/users/{id}/restore` - Restore user

### Chores
- `POST /api/chores` - Create chore (admin only)
- `GET /api/chores` - Get all chores
- `GET /api/chores/{id}` - Get chore by ID
- `GET /api/chores/user/{userId}` - Get user's chores
- `GET /api/chores/month/{yearMonth}` - Get chores for month
- `PUT /api/chores/{id}` - Update chore
- `PATCH /api/chores/{id}/status` - Update chore status
- `DELETE /api/chores/{id}` - Delete single chore
- `DELETE /api/chores/{id}/recursive` - Delete chore & future occurrences

## 🔐 Authentication Flow

1. User registers/logs in with email & password
2. Backend returns JWT token
3. Token stored in localStorage
4. Token sent in Authorization header for protected routes
5. Protected routes validate token with JWT provider

## 📧 Email Notifications

Notifications are sent when:
- Chore is assigned to a user
- Reminder emails (24 hours before, 1 hour before) [Can be configured]

## 🗓️ Recurring Chores

Supported patterns:
- **Daily**: Repeats every N days
- **Weekly**: Repeats on selected days (MON, TUE, etc.)
- **Monthly**: Repeats every N months
- **Custom**: Repeats every N days

When a recurring chore is marked complete, the next occurrence is automatically created.

## 📊 Database Schema

### users table
- id (PK)
- email (UNIQUE)
- password (hashed)
- first_name
- last_name
- role
- active
- created_at
- updated_at

### chores table
- id (PK)
- title
- description
- due_date_time
- status
- priority
- assignee_id (FK → users)
- created_by_id (FK → users)
- recurrence_type
- recurrence_interval
- recurrence_days
- recurrence_end_date
- parent_chore_id (FK for recurring chains)
- created_at
- updated_at

## 🚢 Deployment

### AWS Deployment Steps

1. **RDS PostgreSQL Setup**
   ```bash
   aws rds create-db-instance \
     --db-instance-identifier choreapp-db \
     --db-instance-class db.t3.micro \
     --engine postgres \
     --allocated-storage 20
   ```

2. **Build & Push Docker Images**
   ```bash
   docker build -t choreapp-backend ./backend
   docker build -t choreapp-frontend ./frontend
   docker tag choreapp-backend:latest YOUR_REGISTRY/choreapp-backend:latest
   docker push YOUR_REGISTRY/choreapp-backend:latest
   # Repeat for frontend
   ```

3. **Deploy to AWS AppRunner/ECS**
   - Configure environment variables
   - Set database URL to RDS endpoint
   - Configure JWT secret
   - Set email credentials for notifications

## 🧪 Testing

### Run Backend Tests
```bash
cd backend
mvn test
```

### Run Frontend Tests
```bash
cd frontend
npm test
```

## 📝 Environment Variables

### Backend (application.yml)
- `SPRING_DATASOURCE_URL` - Database URL
- `SPRING_DATASOURCE_USERNAME` - DB username
- `SPRING_DATASOURCE_PASSWORD` - DB password
- `JWT_SECRET` - JWT signing secret
- `JWT_EXPIRATION` - Token expiration (ms)
- `MAIL_HOST` - SMTP host
- `MAIL_USERNAME` - SMTP username
- `MAIL_PASSWORD` - SMTP password

### Frontend (.env)
- `REACT_APP_API_URL` - Backend API URL

## 🐛 Troubleshooting

### Can't connect to database
- Ensure PostgreSQL is running on port 5432
- Check credentials in application.yml
- Verify SPRING_DATASOURCE_URL

### CORS errors
- Check CorsConfig.java allowedOrigins
- Ensure frontend URL is whitelisted

### Email not sending
- Verify SMTP credentials
- Check email service logs
- Ensure firewall allows SMTP port

## 📚 Additional Resources

- [Spring Boot Docs](https://spring.io/projects/spring-boot)
- [React Docs](https://react.dev)
- [PostgreSQL Docs](https://www.postgresql.org/docs/)

## 📄 License

MIT License - feel free to use this for personal or commercial projects.

## 🤝 Contributing

Feel free to submit issues and enhancement requests!

---

**Built with ❤️ for efficient office chore management**
