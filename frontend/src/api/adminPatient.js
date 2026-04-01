import request from './request';

export default {
  page(params) {
    return request.get('/api/admin/patients', { params });
  },
  detail(userId) {
    return request.get(`/api/admin/patients/${userId}`);
  },
  delete(userId) {
    return request.delete(`/api/admin/patients/${userId}`);
  }
};
