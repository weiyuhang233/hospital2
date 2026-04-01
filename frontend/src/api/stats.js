import request from './request';

export default {
  doctor() {
    return request.get('/api/stats/doctor');
  },
  overall() {
    return request.get('/api/stats/overall');
  },
  admin() {
    return request.get('/api/stats/admin');
  },
  adminDashboard(params) {
    return request.get('/api/stats/admin/dashboard', { params });
  }
};