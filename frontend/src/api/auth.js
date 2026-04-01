import request from './request';

export default {
  login(data) {
    return request.post('/api/auth/login', data);
  },
  register(data) {
    return request.post('/api/auth/register', data);
  },
  me() {
    return request.get('/api/auth/me');
  },
  updateProfile(data) {
    return request.put('/api/auth/profile', data);
  },
  changePassword(data) {
    return request.put('/api/auth/password', data);
  }
};
