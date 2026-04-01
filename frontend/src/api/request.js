import axios from 'axios';

const instance = axios.create({
  baseURL: '',
  timeout: 10000
});

instance.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token');
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => Promise.reject(error)
);

instance.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response && error.response.status === 401) {
      const isAdminPath = window.location.pathname.startsWith('/admin');
      localStorage.removeItem('token');
      localStorage.removeItem('profile');
      window.location.href = isAdminPath ? '/admin/login' : '/login';
    }
    return Promise.reject(error);
  }
);

export default instance;
