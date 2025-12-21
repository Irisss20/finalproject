import React, { useContext } from 'react';
import { BrowserRouter as Router, Routes, Route, Navigate } from 'react-router-dom';
import { AuthProvider, AuthContext } from './context/AuthContext';

// Импортируем компоненты
import Login from './components/Auth/Login';
import Register from './components/Auth/Register';
import Catalog from './components/User/Catalog';
import Orders from './components/User/Orders';
import AdminDashboard from './components/Admin/AdminDashboard';
import CourierPanel from './components/Courier/CourierPanel';

function App() {
  return (
    <AuthProvider>
      <Router>
        <Routes>
          <Route path="/login" element={<Login />} />
          <Route path="/register" element={<Register />} />
          
          <Route path="/catalog" element={<ProtectedRoute><Catalog /></ProtectedRoute>} />
          <Route path="/orders" element={<ProtectedRoute><Orders /></ProtectedRoute>} />
          
          <Route path="/admin" element={<AdminRoute><AdminDashboard /></AdminRoute>} />
          <Route path="/courier" element={<CourierRoute><CourierPanel /></CourierRoute>} />
          
          <Route path="/" element={<Navigate to="/login" />} />
        </Routes>
      </Router>
    </AuthProvider>
  );
}

// Защищённый роут (нужна авторизация)
function ProtectedRoute({ children }) {
  const { user, loading } = useContext(AuthContext);
  
  if (loading) return <div style={{padding: '50px', textAlign: 'center'}}>Загрузка...</div>;
  return user ? children : <Navigate to="/login" />;
}

// Роут для админа
function AdminRoute({ children }) {
  const { user, loading } = useContext(AuthContext);
  
  if (loading) return <div style={{padding: '50px', textAlign: 'center'}}>Загрузка...</div>;
  return user && user.role === 'ADMIN' ? children : <Navigate to="/catalog" />;
}

// Роут для курьера
function CourierRoute({ children }) {
  const { user, loading } = useContext(AuthContext);
  
  if (loading) return <div style={{padding: '50px', textAlign: 'center'}}>Загрузка...</div>;
  return user ? children : <Navigate to="/login" />;
}

export default App;
