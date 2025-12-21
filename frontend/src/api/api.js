import axios from 'axios';

const API_URL = 'http://localhost:8080/api';

// Создаём axios instance
const api = axios.create({
  baseURL: API_URL,
  headers: {
    'Content-Type': 'application/json',
  },
});

// Interceptor для добавления токена
api.interceptors.request.use((config) => {
  const token = localStorage.getItem('accessToken');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

// AUTH
export const register = (email, name, password) =>
  api.post('/users/register', { email, name, password });

export const login = (email, password) =>
  api.post('/users/login', { email, password });

export const getCurrentUser = () =>
  api.get('/users/me');

// PRODUCTS & PLACES
export const getPlaces = () =>
  api.get('/places');

export const getProducts = (placeId) =>
  api.get('/products', { params: { placeId } });

// ORDERS
export const createOrder = (userId, items, address) =>
  api.post('/orders', items, { params: { userId, address } });

export const getOrders = (userId) =>
  api.get('/orders', { params: { userId } });

export const getOrderById = (orderId) =>
  api.get(`/orders/${orderId}`);

// CHAT
export const sendMessage = (orderId, message) =>
  api.post(`/orders/${orderId}/chat`, { message });

export const getChatHistory = (orderId) =>
  api.get(`/orders/${orderId}/chat`);

// ADMIN (добавим позже эндпоинты)
export const getAdminUsers = () =>
  api.get('/admin/users');

export const getAdminCouriers = () =>
  api.get('/admin/couriers');

// ADMIN (в конец файла, перед export default)
export const getAdminOrders = () =>
  api.get('/admin/orders');

export const getAdminTickets = () =>
  api.get('/admin/support/tickets');

export const getAdminStats = () =>
  api.get('/admin/stats');


export default api;
