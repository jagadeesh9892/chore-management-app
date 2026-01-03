# Chore Management App - Frontend

> Office Chore Management Application built with React

## Getting Started

### Prerequisites

- Node.js 14+
- npm or yarn

### Installation

```bash
npm install
```

### Running the Development Server

```bash
npm start
```

The app will open at `http://localhost:3000`

### Building for Production

```bash
npm run build
```

## Project Structure

```
src/
  ├── components/     # Reusable components
  ├── pages/         # Page components
  ├── services/      # API integration
  ├── styles/        # CSS files
  ├── App.js         # Main app component
  └── index.js       # Entry point
```

## Features

- 📅 Calendar view (month view) with color-coded chores
- ✅ Mark chores as complete
- 🔄 Support for recurring chores
- 👥 Team member management (for admins)
- 🔐 User authentication (login/register)
- 📋 List view and calendar view modes
- 🎯 Filter chores by assignee and status

## Environment Variables

Create a `.env` file in the project root:

```
REACT_APP_API_URL=http://localhost:8080/api
```

## Available Scripts

- `npm start` - Run development server
- `npm build` - Build for production
- `npm test` - Run tests
- `npm eject` - Eject from Create React App (irreversible)

## Technologies Used

- React 18
- React Router 6
- Axios
- Date-fns
- Lucide React (icons)

## License

MIT
