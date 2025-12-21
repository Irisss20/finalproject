import React, { useState, useEffect } from 'react';
import { getAdminCouriers } from '../../api/api';
import './Admin.css';

function CouriersList() {
  const [couriers, setCouriers] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    loadCouriers();
    
    // Автообновление каждые 10 секунд
    const interval = setInterval(loadCouriers, 10000);
    return () => clearInterval(interval);
  }, []);

  const loadCouriers = async () => {
    try {
      const response = await getAdminCouriers();
      setCouriers(response.data);
    } catch (error) {
      console.error('Ошибка загрузки курьеров:', error);
    } finally {
      setLoading(false);
    }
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
    return <div className="loading">Загрузка курьеров...</div>;
  }

  const stats = {
    total: couriers.length,
    available: couriers.filter(c => c.status === 'AVAILABLE').length,
    busy: couriers.filter(c => c.status === 'BUSY').length,
    offline: couriers.filter(c => c.status === 'OFFLINE').length
  };

  return (
    <div className="list-container">
      <div className="list-header">
        <h2>🚴 Курьеры ({couriers.length})</h2>
        <button onClick={loadCouriers} className="btn-refresh">
          🔄 Обновить
        </button>
      </div>

      {/* СТАТИСТИКА */}
      <div className="stats-grid">
        <div className="stat-card">
          <div className="stat-number">{stats.total}</div>
          <div className="stat-label">Всего</div>
        </div>
        <div className="stat-card green">
          <div className="stat-number">{stats.available}</div>
          <div className="stat-label">Доступно</div>
        </div>
        <div className="stat-card yellow">
          <div className="stat-number">{stats.busy}</div>
          <div className="stat-label">Заняты</div>
        </div>
        <div className="stat-card gray">
          <div className="stat-number">{stats.offline}</div>
          <div className="stat-label">Оффлайн</div>
        </div>
      </div>

      {/* ТАБЛИЦА */}
      <div className="couriers-table">
        <table>
          <thead>
            <tr>
              <th>ID</th>
              <th>Имя</th>
              <th>Транспорт</th>
              <th>Статус</th>
              <th>Координаты</th>
            </tr>
          </thead>
          <tbody>
            {couriers.map(courier => (
              <tr key={courier.id}>
                <td>{courier.id}</td>
                <td>
                  {getTransportIcon(courier.transportType)} {courier.name}
                </td>
                <td>{courier.transportType}</td>
                <td>
                  <span
                    className="status-dot"
                    style={{ backgroundColor: getStatusColor(courier.status) }}
                  >
                    {courier.status === 'AVAILABLE' ? 'Доступен' :
                     courier.status === 'BUSY' ? 'Занят' : 'Оффлайн'}
                  </span>
                </td>
                <td>
                  {courier.latitude && courier.longitude ? (
                    <span className="coordinates">
                      {courier.latitude.toFixed(4)}, {courier.longitude.toFixed(4)}
                    </span>
                  ) : (
                    <span className="no-data">—</span>
                  )}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      <div className="map-link">
        <a href="/courier-map.html" target="_blank" className="btn-map">
          🗺️ Открыть карту курьеров
        </a>
      </div>
    </div>
  );
}

export default CouriersList;
