import React, { FC, useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { addMonths, subMonths } from 'date-fns';
import { LogOut } from 'lucide-react';
import '../styles/Dashboard.css';
import ChoreForm from '../components/ChoreForm';
import ChoreCard from '../components/ChoreCard';
import CalendarView from '../components/CalendarView';
import UserManager from '../components/UserManager';
import { choreAPI, userAPI } from '../services/api';
import { Chore, UserDTO } from '../types';

const Dashboard: FC = () => {
  const navigate = useNavigate();
  const [chores, setChores] = useState<Chore[]>([]);
  const [users, setUsers] = useState<UserDTO[]>([]);
  const [showForm, setShowForm] = useState(false);
  const [currentMonth, setCurrentMonth] = useState(new Date());
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [userRole, setUserRole] = useState<string>('');
  const [activeTab, setActiveTab] = useState<'calendar' | 'list' | 'team'>('calendar');

  useEffect(() => {
    const role = localStorage.getItem('userRole');
    setUserRole(role || '');
    loadData();
  }, []);

  const loadData = async () => {
    try {
      setLoading(true);
      const [choresRes, usersRes] = await Promise.all([
        choreAPI.getAllChores(),
        userAPI.getAllUsers(),
      ]);
      setChores(choresRes.data);
      setUsers(usersRes.data);
    } catch (err: any) {
      setError(err.response?.data?.message || 'Failed to load data');
    } finally {
      setLoading(false);
    }
  };

  const handleChoreCreated = (newChore: Chore) => {
    setChores([...chores, newChore]);
    setShowForm(false);
  };

  const handleChoreComplete = async (choreId: number) => {
    try {
      const response = await choreAPI.updateChoreStatus(choreId, 'COMPLETED');
      setChores(chores.map((c) => (c.id === choreId ? response.data : c)));
    } catch (err: any) {
      setError(err.response?.data?.message || 'Failed to update chore');
    }
  };

  const handleChoreDelete = async (choreId: number) => {
    if (window.confirm('Are you sure you want to delete this chore?')) {
      try {
        await choreAPI.deleteChore(choreId);
        setChores(chores.filter((c) => c.id !== choreId));
      } catch (err: any) {
        setError(err.response?.data?.message || 'Failed to delete chore');
      }
    }
  };

  const handleLogout = () => {
    localStorage.clear();
    navigate('/login');
  };

  const handleUserAdded = () => {
    loadData();
  };

  const userName = localStorage.getItem('userName') || 'User';
  const filteredChores = chores.filter(
    (chore) =>
      chore.dueDateTime &&
      new Date(chore.dueDateTime).getMonth() === currentMonth.getMonth() &&
      new Date(chore.dueDateTime).getFullYear() === currentMonth.getFullYear()
  );

  if (loading) {
    return <div className="loading">Loading...</div>;
  }

  return (
    <div className="dashboard">
      <header className="dashboard-header">
        <div className="header-content">
          <h1>📋 Chore Manager</h1>
          <div className="header-right">
            <span>Welcome, {userName}</span>
            <button className="btn-logout" onClick={handleLogout}>
              <LogOut size={18} />
              Logout
            </button>
          </div>
        </div>
      </header>

      {error && (
        <div className="error-message">
          {error}
          <button onClick={() => setError(null)}>✕</button>
        </div>
      )}

      <div className="dashboard-container">
        <div className="tabs">
          <button
            className={`tab-btn ${activeTab === 'calendar' ? 'active' : ''}`}
            onClick={() => setActiveTab('calendar')}
          >
            📅 Calendar
          </button>
          <button
            className={`tab-btn ${activeTab === 'list' ? 'active' : ''}`}
            onClick={() => setActiveTab('list')}
          >
            📝 All Chores
          </button>
          {userRole === 'ADMIN' && (
            <button
              className={`tab-btn ${activeTab === 'team' ? 'active' : ''}`}
              onClick={() => setActiveTab('team')}
            >
              👥 Team Members
            </button>
          )}
        </div>

        {activeTab === 'calendar' && (
          <div className="tab-content">
            <CalendarView
              chores={filteredChores}
              currentMonth={currentMonth}
              onPrevMonth={() => setCurrentMonth(subMonths(currentMonth, 1))}
              onNextMonth={() => setCurrentMonth(addMonths(currentMonth, 1))}
            />
          </div>
        )}

        {activeTab === 'list' && (
          <div className="tab-content">
            <div className="list-header">
              <h2>Chores</h2>
              {userRole === 'ADMIN' && (
                <button
                  className="btn-new-chore"
                  onClick={() => setShowForm(!showForm)}
                >
                  ➕ New Chore
                </button>
              )}
            </div>

            {showForm && userRole === 'ADMIN' && (
              <ChoreForm
                onChoreCreated={handleChoreCreated}
                onCancel={() => setShowForm(false)}
                assignees={users}
              />
            )}

            <div className="chores-grid">
              {chores.length === 0 ? (
                <p className="no-chores">No chores yet. Create one to get started!</p>
              ) : (
                chores.map((chore) => (
                  <ChoreCard
                    key={chore.id}
                    chore={chore}
                    onComplete={handleChoreComplete}
                    onDelete={handleChoreDelete}
                    onEdit={() => {}}
                  />
                ))
              )}
            </div>
          </div>
        )}

        {activeTab === 'team' && userRole === 'ADMIN' && (
          <div className="tab-content">
            <UserManager onUserAdded={handleUserAdded} />
          </div>
        )}
      </div>
    </div>
  );
};

export default Dashboard;
