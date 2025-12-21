import React, { useState, useContext, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { createOrder } from '../../api/api';
import { AuthContext } from '../../context/AuthContext';
import './User.css';

function Cart({ cart, updateQuantity, removeFromCart, totalWeight, totalPrice, onClose }) {
  const [address, setAddress] = useState('');
  const [addressCoords, setAddressCoords] = useState(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  
  const { user } = useContext(AuthContext);
  const navigate = useNavigate();

  // Слушаем сообщения от карты
  useEffect(() => {
    const handleMessage = (event) => {
      if (event.data.type === 'ADDRESS_SELECTED') {
        const { address, latitude, longitude } = event.data.data;
        setAddress(address);
        setAddressCoords({ latitude, longitude });
        console.log('✅ Адрес выбран:', { address, latitude, longitude });
      }
    };

    window.addEventListener('message', handleMessage);
    return () => window.removeEventListener('message', handleMessage);
  }, []);

  const openAddressPicker = () => {
    // Открываем окно выбора адреса
    const width = 800;
    const height = 600;
    const left = (window.screen.width - width) / 2;
    const top = (window.screen.height - height) / 2;
    
    window.open(
      '/address-picker.html',
      'addressPicker',
      `width=${width},height=${height},left=${left},top=${top}`
    );
  };

  const handleCheckout = async () => {
    if (!address.trim()) {
      setError('Выберите адрес доставки на карте');
      return;
    }

    if (address.trim().length < 10) {
      setError('Адрес слишком короткий. Выберите полный адрес на карте.');
      return;
    }

    if (totalWeight > 15) {
      setError('Превышен лимит веса 15 кг!');
      return;
    }

    setLoading(true);
    setError('');

    try {
      const items = cart.map(item => ({
        productId: item.id,
        quantity: item.quantity
      }));

      await createOrder(user.id, items, address);
      
      alert('✅ Заказ успешно создан!');
      navigate('/orders');
    } catch (err) {
      setError(err.response?.data?.message || 'Ошибка создания заказа');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="cart-sidebar">
      <div className="cart-header">
        <h2>🛒 Корзина</h2>
        <button onClick={onClose} className="btn-close">✕</button>
      </div>

      {cart.length === 0 ? (
        <div className="cart-empty">
          <p>Корзина пуста</p>
        </div>
      ) : (
        <>
          <div className="cart-items">
            {cart.map(item => (
              <div key={item.id} className="cart-item">
                <div className="cart-item-info">
                  <h4>{item.name}</h4>
                  <p className="cart-item-place">{item.placeName}</p>
                  <p className="cart-item-price">{item.price} сом × {item.quantity}</p>
                </div>
                <div className="cart-item-controls">
                  <button
                    onClick={() => updateQuantity(item.id, item.quantity - 1)}
                    className="btn-qty"
                  >
                    −
                  </button>
                  <span className="qty-display">{item.quantity}</span>
                  <button
                    onClick={() => updateQuantity(item.id, item.quantity + 1)}
                    className="btn-qty"
                  >
                    +
                  </button>
                  <button
                    onClick={() => removeFromCart(item.id)}
                    className="btn-remove"
                  >
                    🗑️
                  </button>
                </div>
              </div>
            ))}
          </div>

          <div className="cart-summary">
            <div className="summary-row">
              <span>Вес:</span>
              <strong className={totalWeight > 15 ? 'text-danger' : ''}>
                {totalWeight.toFixed(2)} / 15 кг
              </strong>
            </div>
            <div className="summary-row">
              <span>Итого:</span>
              <strong>{totalPrice.toFixed(2)} сом</strong>
            </div>
          </div>

          <div className="cart-checkout">
            {/* ВЫБОР АДРЕСА НА КАРТЕ */}
            <div className="address-selector">
              {address ? (
                <div className="selected-address">
                  <div className="address-icon">📍</div>
                  <div className="address-content">
                    <div className="address-label">Адрес доставки:</div>
                    <div className="address-text">{address}</div>
                  </div>
                  <button 
                    onClick={openAddressPicker} 
                    className="btn-change-address"
                    type="button"
                  >
                    Изменить
                  </button>
                </div>
              ) : (
                <button 
                  onClick={openAddressPicker} 
                  className="btn-select-address"
                  type="button"
                >
                  📍 Выбрать адрес на карте
                </button>
              )}
            </div>
            
            {error && <div className="error-message">{error}</div>}
            
            <button
              onClick={handleCheckout}
              disabled={loading || totalWeight > 15 || !address}
              className="btn-checkout"
            >
              {loading ? 'Оформление...' : 'Оформить заказ'}
            </button>
          </div>
        </>
      )}
    </div>
  );
}

export default Cart;
