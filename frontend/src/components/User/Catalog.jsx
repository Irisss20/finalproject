import React, { useState, useEffect, useContext } from 'react';
import { useNavigate } from 'react-router-dom';
import { getPlaces, getProducts } from '../../api/api';
import { AuthContext } from '../../context/AuthContext';
import Cart from './Cart';
import './User.css';

function Catalog() {
  const [places, setPlaces] = useState([]);
  const [products, setProducts] = useState([]);
  const [selectedPlace, setSelectedPlace] = useState(null);
  const [cart, setCart] = useState([]);
  const [showCart, setShowCart] = useState(false);
  const [loading, setLoading] = useState(true);
  
  const { user, logoutUser } = useContext(AuthContext);
  const navigate = useNavigate();

  useEffect(() => {
    loadPlaces();
  }, []);

  const loadPlaces = async () => {
    try {
      const response = await getPlaces();
      setPlaces(response.data);
    } catch (error) {
      console.error('Ошибка загрузки мест:', error);
    } finally {
      setLoading(false);
    }
  };

  const loadProducts = async (placeId) => {
    try {
      const response = await getProducts(placeId);
      setProducts(response.data);
      setSelectedPlace(placeId);
    } catch (error) {
      console.error('Ошибка загрузки товаров:', error);
    }
  };

  const addToCart = (product, place) => {
    const placeInfo = places.find(p => p.id === place);
    
    // Проверка правила: нельзя 2 ресторана
    const restaurantsInCart = cart.filter(item => item.placeType === 'RESTAURANT');
    if (placeInfo.type === 'RESTAURANT' && restaurantsInCart.length > 0) {
      const existingRestaurant = restaurantsInCart[0];
      if (existingRestaurant.placeId !== placeInfo.id) {
        alert('❌ Нельзя добавлять товары из двух разных ресторанов!');
        return;
      }
    }

    const existingItem = cart.find(item => item.id === product.id);
    
    if (existingItem) {
      setCart(cart.map(item =>
        item.id === product.id
          ? { ...item, quantity: item.quantity + 1 }
          : item
      ));
    } else {
      setCart([...cart, {
        ...product,
        quantity: 1,
        placeId: placeInfo.id,
        placeName: placeInfo.name,
        placeType: placeInfo.type
      }]);
    }
  };

  const removeFromCart = (productId) => {
    setCart(cart.filter(item => item.id !== productId));
  };

  const updateQuantity = (productId, newQuantity) => {
    if (newQuantity === 0) {
      removeFromCart(productId);
    } else {
      setCart(cart.map(item =>
        item.id === productId
          ? { ...item, quantity: newQuantity }
          : item
      ));
    }
  };

  const totalWeight = cart.reduce((sum, item) => sum + (item.weightKg * item.quantity), 0);
  const totalPrice = cart.reduce((sum, item) => sum + (item.price * item.quantity), 0);
  const cartCount = cart.reduce((sum, item) => sum + item.quantity, 0);

  if (loading) {
    return <div className="loading">Загрузка...</div>;
  }

  return (
    <div className="catalog-container">
      {/* HEADER */}
      <header className="catalog-header">
        <div className="header-content">
          <h1>🚴 Delivery Service</h1>
          <div className="header-right">
            <span>Привет, {user?.name}!</span>
            <button onClick={() => navigate('/orders')} className="btn-secondary">
              📦 Мои заказы
            </button>
            <button onClick={() => setShowCart(!showCart)} className="btn-cart">
              🛒 Корзина {cartCount > 0 && `(${cartCount})`}
            </button>
            <button onClick={logoutUser} className="btn-logout">
              Выйти
            </button>
          </div>
        </div>
      </header>

      <div className="catalog-content">
        {/* SIDEBAR - МЕСТА */}
        <aside className="places-sidebar">
          <h2>Магазины и рестораны</h2>
          <div className="places-list">
            {places.map(place => (
              <div
                key={place.id}
                className={`place-card ${selectedPlace === place.id ? 'active' : ''}`}
                onClick={() => loadProducts(place.id)}
              >
                <div className="place-icon">
                  {place.type === 'SHOP' ? '🏪' : '🍽️'}
                </div>
                <div className="place-info">
                  <h3>{place.name}</h3>
                  <p>{place.type === 'SHOP' ? 'Магазин' : 'Ресторан'}</p>
                  <p className="place-address">{place.street}, {place.house}</p>
                </div>
              </div>
            ))}
          </div>
        </aside>

        {/* MAIN - ТОВАРЫ */}
        <main className="products-main">
          {!selectedPlace ? (
            <div className="placeholder">
              <h2>👈 Выберите магазин или ресторан</h2>
              <p>Товары появятся здесь</p>
            </div>
          ) : products.length === 0 ? (
            <div className="placeholder">
              <h2>📭 Товары не найдены</h2>
            </div>
          ) : (
            <>
              <h2>Товары</h2>
              <div className="products-grid">
                {products.map(product => (
                  <div key={product.id} className="product-card">
                    <h3>{product.name}</h3>
                    <p className="product-price">{product.price} сом</p>
                    <p className="product-weight">⚖️ {product.weightKg} кг</p>
                    <button
                      onClick={() => addToCart(product, selectedPlace)}
                      className="btn-add-cart"
                    >
                      + В корзину
                    </button>
                  </div>
                ))}
              </div>
            </>
          )}
        </main>

        {/* CART SIDEBAR */}
        {showCart && (
          <Cart
            cart={cart}
            updateQuantity={updateQuantity}
            removeFromCart={removeFromCart}
            totalWeight={totalWeight}
            totalPrice={totalPrice}
            onClose={() => setShowCart(false)}
          />
        )}
      </div>
    </div>
  );
}

export default Catalog;
