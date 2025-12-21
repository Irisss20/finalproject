import React, { useState, useEffect } from 'react';
import { getChatHistory, sendMessage } from '../../api/api';
import './User.css';

function OrderDetails({ order, onClose, onUpdate }) {
  const [chatMessages, setChatMessages] = useState([]);
  const [newMessage, setNewMessage] = useState('');
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    loadChat();
  }, [order.id]);

  const loadChat = async () => {
    try {
      const response = await getChatHistory(order.id);
      setChatMessages(response.data);
    } catch (error) {
      console.error('Ошибка загрузки чата:', error);
    }
  };

  const handleSendMessage = async () => {
    if (!newMessage.trim()) return;

    setLoading(true);
    try {
      await sendMessage(order.id, newMessage);
      setNewMessage('');
      
      // Перезагрузка чата после отправки
      setTimeout(loadChat, 500);
    } catch (error) {
      console.error('Ошибка отправки сообщения:', error);
      alert('Ошибка отправки сообщения');
    } finally {
      setLoading(false);
    }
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

  const getSenderIcon = (senderType) => {
    return senderType === 'USER' ? '👤' :
           senderType === 'COURIER_BOT' ? '🚴' : '💬';
  };

  return (
    <div className="order-details-panel">
      <div className="panel-header">
        <h2>Заказ #{order.id}</h2>
        <button onClick={onClose} className="btn-close">✕</button>
      </div>

      <div className="panel-content">
        {/* СТАТУС */}
        <div className="detail-section">
          <h3>Статус</h3>
          <div
            className="status-badge"
            style={{ backgroundColor: getStatusColor(order.status) }}
          >
            {order.status === 'CREATED' && '📝 Создан'}
            {order.status === 'ASSIGNED' && '✅ Курьер назначен'}
            {order.status === 'IN_DELIVERY' && '🚴 В доставке'}
            {order.status === 'DELIVERED' && '✅ Доставлен'}
            {order.status === 'CANCELED' && '❌ Отменён'}
          </div>
        </div>
        {/* КНОПКА ОТКРЫТЬ КАРТУ */}
        {order.courierId && (
          <div className="detail-section">
            <h3>🗺️ Отслеживание</h3>
            <a
              href={`/order-map.html?orderId=${order.id}`}
              target="_blank"
              rel="noreferrer"
              className="btn-map-track"
            >
              Открыть карту доставки
            </a>
          </div>
        )}
        

        {/* АДРЕС */}
        <div className="detail-section">
          <h3>Адрес доставки</h3>
          <p>📍 {order.address}</p>
        </div>

        {/* КУРЬЕР */}
        {order.courierId && (
          <div className="detail-section">
            <h3>Курьер</h3>
            <p>🚴 Курьер #{order.courierId}</p>
          </div>
        )}

        {/* ВРЕМЯ */}
        {order.estimatedMinutes && (
          <div className="detail-section">
            <h3>Время доставки</h3>
            <p>⏱️ Примерно {order.estimatedMinutes} минут</p>
          </div>
        )}

        {/* ТОВАРЫ */}
        <div className="detail-section">
          <h3>Товары</h3>
          <div className="order-items-list">
            {order.items.map(item => (
              <div key={item.id} className="order-item">
                <div>
                  <strong>Товар #{item.productId}</strong>
                  <p>Количество: {item.quantity} шт.</p>
                </div>
                <div className="order-item-price">
                  {item.total.toFixed(2)} сом
                </div>
              </div>
            ))}
          </div>
          <div className="order-total">
            <strong>Общий вес:</strong> {order.totalWeightKg.toFixed(2)} кг
          </div>
        </div>

        {/* ЧАТ */}
        <div className="detail-section chat-section">
          <h3>💬 Чат с курьером</h3>
          
          <div className="chat-messages">
            {chatMessages.length === 0 ? (
              <p className="chat-empty">Сообщений пока нет</p>
            ) : (
              chatMessages.map((msg, index) => (
                <div
                  key={index}
                  className={`chat-message ${msg.senderType === 'USER' ? 'user' : 'other'}`}
                >
                  <div className="message-header">
                    <span className="sender-icon">{getSenderIcon(msg.senderType)}</span>
                    <span className="message-time">
                      {new Date(msg.createdAt).toLocaleTimeString('ru-RU', {
                        hour: '2-digit',
                        minute: '2-digit'
                      })}
                    </span>
                  </div>
                  <div className="message-text">{msg.message}</div>
                </div>
              ))
            )}
          </div>

          <div className="chat-input">
            <input
              type="text"
              placeholder="Напишите сообщение..."
              value={newMessage}
              onChange={(e) => setNewMessage(e.target.value)}
              onKeyPress={(e) => e.key === 'Enter' && handleSendMessage()}
              disabled={loading}
            />
            <button
              onClick={handleSendMessage}
              disabled={loading || !newMessage.trim()}
              className="btn-send"
            >
              {loading ? '...' : '📤'}
            </button>
          </div>
        </div>
      </div>
    </div>
  );
}

export default OrderDetails;
