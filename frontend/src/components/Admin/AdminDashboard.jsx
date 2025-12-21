import React, { useState, useContext } from 'react';
import { useNavigate } from 'react-router-dom';
import { AuthContext } from '../../context/AuthContext';
import UsersList from './UsersList';
import CouriersList from './CouriersList';
import './Admin.css';

function AdminDashboard() {
  const [activeTab, setActiveTab] = useState('users');
  const { user, logoutUser } = useContext(AuthContext);
  const navigate = useNavigate();

  return (
    <div className="admin-container">
      {/* HEADER */}
      <header className="admin-header">
        <div className="header-content">
          <h1>⚙️ Админ-панель</h1>
          <div className="header-right">
            <span>Админ: {user?.name}</span>
            <button onClick={() => navigate('/catalog')} className="btn-secondary">
              🏪 В каталог
            </button>
            <button onClick={logoutUser} className="btn-logout">
              Выйти
            </button>
          </div>
        </div>
      </header>

      <div className="admin-content">
        {/* SIDEBAR */}
        <aside className="admin-sidebar">
          <nav className="admin-nav">
            <button
              className={`nav-item ${activeTab === 'users' ? 'active' : ''}`}
              onClick={() => setActiveTab('users')}
            >
              👥 Пользователи
            </button>
            <button
              className={`nav-item ${activeTab === 'couriers' ? 'active' : ''}`}
              onClick={() => setActiveTab('couriers')}
            >
              🚴 Курьеры
            </button>
            <button
              className={`nav-item ${activeTab === 'tickets' ? 'active' : ''}`}
              onClick={() => setActiveTab('tickets')}
            >
              💬 Поддержка
            </button>
          </nav>
        </aside>

        {/* MAIN CONTENT */}
        <main className="admin-main">
          {activeTab === 'users' && <UsersList />}
          {activeTab === 'couriers' && <CouriersList />}
          {activeTab === 'tickets' && (
            <div className="placeholder">
              <h2>💬 Тикеты поддержки</h2>
              <p>Раздел в разработке</p>
            </div>
          )}
        </main>
      </div>
    </div>
  );
}

export default AdminDashboard;
