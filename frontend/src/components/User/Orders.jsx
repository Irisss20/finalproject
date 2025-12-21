import React, { useState, useEffect, useContext } from 'react';
import { useNavigate } from 'react-router-dom';
import { getOrders } from '../../api/api';
import { AuthContext } from '../../context/AuthContext';
import OrderDetails from './OrderDetails';
import './User.css';

function Orders() {
  const [orders, setOrders] = useState([]);
  const [selectedOrder, setSelectedOrder] = useState(null);
  const [loading, setLoading] = useState(true);
  
  const { user, logoutUser } = useContext(AuthContext);
  const navigate = useNavigate();

  useEffect(() => {
    loadOrders();
  }, []);

  const loadOrders = async () => {
    try {
      const response = await getOrders(user.id);
      setOrders(response.data);
    } catch (error) {
      console.error('Ошибка загрузки заказов:', error);
    } finally {
      setLoading(false);
    }
  };

  const getStatusText = (status) => {
    const statusMap = {
      'CREATED': 'Создан',
      'ASSIGNED': 'Курьер назначен',
      'IN_DELIVERY': 'В доставке',
      'DELIVERED': 'Доставлен',
      'CANCELED': 'Отменён'
    };
    return statusMap[status] || status;
  };

  const getStatusColor = (status) => {
    const colorMap = {
      'CREATED': '#ffc107',
      'ASSIGNED': '#17a2b8',
      'IN_DELIVERY': '#007bff',
      'DELIVERED': '#28a745',
      'CANCELED': '#dc3545'
    };
    return colorMap[status] || '#999';
  };

  if (loading) {
    return <div className="loading">Загрузка заказов...</div>;
  }

  return (
    <div className="orders-container">
      {/* HEADER */}
      <header className="catalog-header">
        <div className="header-content">
          <h1>🚴 Delivery Service</h1>
          <div className="header-right">
            <span>Привет, {user?.name}!</span>
            <button onClick={() => navigate('/catalog')} className="btn-secondary">
              🏪 Каталог
            </button>
            <button onClick={logoutUser} className="btn-logout">
              Выйти
            </button>
          </div>
        </div>
      </header>

      <div className="orders-content">
        {/* СПИСОК ЗАКАЗОВ */}
        <div className="orders-list-section">
          <h2>📦 Мои заказы</h2>
          
          {orders.length === 0 ? (
            <div className="placeholder">
              <p>У вас пока нет заказов</p>
              <button onClick={() => navigate('/catalog')} className="btn-primary">
                Перейти в каталог
              </button>
            </div>
          ) : (
            <div className="orders-list">
              {orders.map(order => (
                <div
                  key={order.id}
                  className={`order-card ${selectedOrder?.id === order.id ? 'active' : ''}`}
                  onClick={() => setSelectedOrder(order)}
                >
                  <div className="order-header">
                    <span className="order-id">Заказ #{order.id}</span>
                    <span
                      className="order-status"
                      style={{ color: getStatusColor(order.status) }}
                    >
                      {getStatusText(order.status)}
                    </span>
                  </div>
                  
                  <div className="order-info">
                    <p>📍 {order.address}</p>
                    <p>⚖️ {order.totalWeightKg.toFixed(2)} кг</p>
                    {order.estimatedMinutes && (
                      <p>⏱️ ~{order.estimatedMinutes} мин</p>
                    )}
                  </div>
                  
                  <div className="order-items-preview">
                    {order.items.length} товар(ов)
                  </div>
                </div>
              ))}
            </div>
          )}
        </div>

        {/* ДЕТАЛИ ЗАКАЗА */}
        {selectedOrder && (
          <OrderDetails
            order={selectedOrder}
            onClose={() => setSelectedOrder(null)}
            onUpdate={loadOrders}
          />
        )}
      </div>
    </div>
  );
}

export default Orders;
