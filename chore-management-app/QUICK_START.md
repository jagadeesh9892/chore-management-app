# Quick Start Guide - Chore Management App

Get the application up and running in minutes!

## 🚀 Option 1: Run with Docker Compose (Easiest)

### Prerequisites
- Docker & Docker Compose installed

### Steps

1. **Navigate to project directory**
   ```bash
   cd /Users/jagadeeshkonduru/eclipse-workspace/chore-management-app
   ```

2. **Start all services**
   ```bash
   docker-compose up --build
   ```

3. **Access the app**
   - **Frontend**: http://localhost:3000
   - **Backend API**: http://localhost:8080/api/health
   - **Database**: localhost:5432

4. **Create an account**
   - Go to http://localhost:3000/register
   - Fill in your details
   - Click Register

5. **Login**
   - Use your email and password
   - You're now in the dashboard!

### Stopping the app
```bash
docker-compose down
```

---

## 🛠️ Option 2: Run Locally (Development)

### Prerequisites
- Java 17+
- Maven 3.8+
- Node.js 14+
- PostgreSQL 12+

### Backend Setup

1. **Create PostgreSQL database**
   ```bash
   createdb choreapp_db
   psql choreapp_db
   CREATE USER choreapp_user WITH PASSWORD 'choreapp_password';
   GRANT ALL PRIVILEGES ON DATABASE choreapp_db TO choreapp_user;
   \q
   ```

2. **Build backend**
   ```bash
   cd backend
   mvn clean install
   ```

3. **Run backend**
   ```bash
   mvn spring-boot:run
   ```
   Backend will start at `http://localhost:8080`

### Frontend Setup

1. **Install dependencies** (in a new terminal)
   ```bash
   cd frontend
   npm install
   ```

2. **Start frontend dev server**
   ```bash
   npm start
   ```
   Frontend will open at `http://localhost:3000`

### Using the App

1. Register a new account
2. Create a chore (admin only)
3. View chores on calendar
4. Mark chores as complete

---

## 👤 User Roles

### Admin
- Create/edit/delete chores
- Manage team members
- View all chores
- Assign chores to team members

### Member
- View assigned chores
- Mark own chores as complete
- View calendar (read-only)

---

## 📝 Creating Your First Chore

1. **Admin login** to your account
2. Click **"+ New Chore"** button
3. Fill in the form:
   - **Title**: "Clean Kitchen" 
   - **Description**: (optional)
   - **Due Date & Time**: Pick a future date
   - **Priority**: Low/Medium/High
   - **Assign To**: Select a team member
   - **Recurrence**: Optional (Daily/Weekly/Monthly)
4. Click **"Create Chore"**
5. Team member will receive email notification

---

## 🔄 Setting Up Recurring Chores

1. In the Create Chore form, select a **Recurrence Type**
2. For **Weekly** chores, specify days: `MON,WED,FRI`
3. Set **Repeat Every**: (e.g., 1 = every week, 2 = every 2 weeks)
4. (Optional) Set an **End Date** to stop recurrence
5. Save the chore
6. When the chore is marked complete, next occurrence auto-generates

---

## 📅 Using the Calendar

- **Month View** (default): See all chores for the month
- **Colors**: 
  - 🟠 Orange = Pending
  - 🟢 Green = Completed  
  - 🔴 Red = Overdue
- **Filters**: 
  - **Assignee**: "My Chores" or "All Chores"
  - **Status**: Filter by Pending/Completed/Overdue
- **Click a day** to see detailed view

---

## 🔐 Authentication

- **JWT Tokens**: Automatically stored in browser
- **Auto-Logout**: Token expires after 24 hours (or configured time)
- **Logout**: Click logout button to clear session

---

## 📧 Email Notifications

Users receive emails when:
- ✉️ Assigned a new chore
- 📬 Reminder 1 day before due date
- 📬 Reminder 1 hour before due date

(Email setup required in `application.yml`)

---

## 🧪 Test Scenario

### Setup
1. Register as Admin: `admin@example.com` / `password123`
2. Register as Member: `john@example.com` / `password123`

### Create a Recurring Chore
1. Login as Admin
2. Create chore: "Weekly Team Sync"
   - Due: Next Monday, 2:00 PM
   - Assign to: John
   - Recurrence: Weekly (MON only)
3. Send

### Complete the Chore
1. Login as John
2. View calendar
3. Find "Weekly Team Sync" chore
4. Click "Mark Complete"
5. Next Monday's chore auto-generates

---

## 🔧 Configuration

### Change API URL (Frontend)
Edit `frontend/.env`:
```
REACT_APP_API_URL=http://your-api-url:8080/api
```

### Change Database (Backend)
Edit `backend/src/main/resources/application.yml`:
```yaml
spring:
  datasource:
    url: jdbc:postgresql://your-host:5432/choreapp_db
    username: your_user
    password: your_password
```

### Change JWT Secret (Backend)
Set environment variable:
```bash
export JWT_SECRET=your-secure-random-string
```

---

## 📊 Database Tables

Auto-created on startup:

**users** table
- id, email, password, firstName, lastName, role, active, createdAt, updatedAt

**chores** table
- id, title, description, dueDateTime, status, priority, assigneeId, createdById, recurrenceType, recurrenceInterval, recurrenceDays, recurrenceEndDate, parentChoreId, createdAt, updatedAt

---

## 🐛 Troubleshooting

### "Connection refused" on startup
- **Backend**: Ensure PostgreSQL is running
- **Frontend**: Ensure backend is running on port 8080

### "Invalid credentials" on login
- Check email/password are correct
- Try registering a new account first

### Calendar not loading
- Check browser console for errors
- Verify backend API is accessible

### Chores not saving
- Ensure you're logged in as Admin
- Check backend logs for errors

---

## 📚 Helpful Links

- Backend API Docs: See [backend/README.md](backend/README.md)
- Frontend Docs: See [frontend/README.md](frontend/README.md)
- Full Project Docs: See [README.md](README.md)

---

## 🚀 Next Steps

1. Customize the look and feel (colors, fonts in CSS)
2. Add more chore properties (time estimates, tags, etc.)
3. Set up email notifications with real SMTP server
4. Deploy to cloud (AWS/Azure/GCP)
5. Add mobile app support

---

## 💡 Tips

- **Bulk create chores**: Use Postman/curl to POST multiple chores
- **Test notifications**: Update SMTP config to use Gmail with app password
- **Dark mode**: Add theme toggle in dashboard
- **Export**: Add CSV export of chores/calendar

---

## ❓ Questions?

Check the README files or review the code comments for details!

**Happy chore managing! 🎉**
