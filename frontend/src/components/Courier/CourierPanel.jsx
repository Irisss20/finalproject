import React, { useState, useEffect, useContext } from 'react';
import { useNavigate } from 'react-router-dom';
import { AuthContext } from '../../context/AuthContext';
import { getAdminCouriers } from '../../api/api';
import './Courier.css';

function CourierPanel() {
  const [courier, setCourier] = useState(null);
  const [orders, setOrders] = useState([]);
  const [loading, setLoading] = useState(true);
  
  const { user, logoutUser } = useContext(AuthContext);
  const navigate = useNavigate();

  useEffect(() => {
    loadCourierData();
  }, []);

  const loadCourierData = async () => {
    try {
      // Имитация: берём первого курьера из списка
      const response = await getAdminCouriers();
      if (response.data.length > 0) {
        setCourier(response.data[0]);
      }
      
      // Имитация заказов (пустой список для упрощения)
      setOrders([]);
    } catch (error) {
      console.error('Ошибка загрузки данных курьера:', error);
    } finally {
      setLoading(false);
    }
  };

  const getStatusText = (status) => {
    return status === 'AVAILABLE' ? 'Доступен' :
           status === 'BUSY' ? 'Занят' :
           status === 'OFFLINE' ? 'Оффлайн' : status;
  };

  const getStatusColor = (status) => {
    return status === 'AVAILABLE' ? '#28a745' :
           status === 'BUSY' ? '#ffc107' : '#6c757d';
  };

  const getTransportIcon = (type) => {
    return type === 'FOOT' ? '🚶' :
           type === 'BIKE' ? '🚴' :
           type === 'CAR' ? '🚗' : '🛵';
  };

  if (loading) {
    return <div className="loading">Загрузка...</div>;
  }

  if (!courier) {
    return (
      <div className="courier-panel">
        <header className="courier-header">
          <h1>🚴 Панель курьера</h1>
        </header>
        <div className="placeholder">
          <h2>⚠️ Курьер не найден</h2>
          <p>Данные курьера недоступны</p>
        </div>
      </div>
    );
  }

  return (
    <div className="courier-panel">
      {/* HEADER */}
      <header className="courier-header">
        <div className="header-content">
          <h1>🚴 Панель курьера</h1>
          <div className="header-right">
            <span>Курьер: {user?.name}</span>
            <button onClick={() => navigate('/catalog')} className="btn-secondary">
              🏪 Каталог
            </button>
            <button onClick={logoutUser} className="btn-logout">
              Выйти
            </button>
          </div>
        </div>
      </header>

      <div className="courier-content">
        {/* ПРОФИЛЬ КУРЬЕРА */}
        <div className="courier-card">
          <h2>👤 Мой профиль</h2>
          
          <div className="profile-info">
            <div className="info-row">
              <span className="label">ID:</span>
              <span className="value">{courier.id}</span>
            </div>
            
            <div className="info-row">
              <span className="label">Имя:</span>
              <span className="value">
                {getTransportIcon(courier.transportType)} {courier.name}
              </span>
            </div>
            
            <div className="info-row">
              <span className="label">Транспорт:</span>
              <span className="value">{courier.transportType}</span>
            </div>
            
            <div className="info-row">
              <span className="label">Статус:</span>
              <span 
                className="status-badge"
                style={{ backgroundColor: getStatusColor(courier.status) }}
              >
                {getStatusText(courier.status)}
              </span>
            </div>

            {courier.latitude && courier.longitude && (
              <div className="info-row">
                <span className="label">Координаты:</span>
                <span className="value coordinates">
                  {courier.latitude.toFixed(5)}, {courier.longitude.toFixed(5)}
                </span>
              </div>
            )}
          </div>
        </div>

        {/* ТЕКУЩИЕ ЗАКАЗЫ */}
        <div className="courier-card">
          <h2>📦 Мои заказы</h2>
          
          {orders.length === 0 ? (
            <div className="empty-state">
              <p>📭 Нет активных заказов</p>
              <p className="hint">Вы доступны для новых заказов</p>
            </div>
          ) : (
            <div className="orders-list">
              {orders.map(order => (
                <div key={order.id} className="order-item">
                  <div className="order-header">
                    <strong>Заказ #{order.id}</strong>
                    <span className="order-status">{order.status}</span>
                  </div>
                  <p>📍 {order.address}</p>
                </div>
              ))}
            </div>
          )}
        </div>

        {/* КАРТА */}
        <div className="courier-card">
          <h2>🗺️ Карта доставки</h2>
          <div className="map-placeholder">
            <p>Интеграция 2GIS карты</p>
            <a 
              href="/courier-map.html" 
              target="_blank" 
              rel="noreferrer"
              className="btn-map"
            >
              Открыть полную карту
            </a>
          </div>
        </div>

        {/* СТАТИСТИКА */}
        <div className="courier-card">
          <h2>📊 Статистика</h2>
          <div className="stats-grid-small">
            <div className="stat-item">
              <div className="stat-number">0</div>
              <div className="stat-label">Заказов сегодня</div>
            </div>
            <div className="stat-item">
              <div className="stat-number">0</div>
              <div className="stat-label">Завершено</div>
            </div>
            <div className="stat-item">
              <div className="stat-number">—</div>
              <div className="stat-label">Средняя оценка</div>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}

export default CourierPanel;
