import request from './request';

export default {
  page(params) {
    return request.get('/api/doctor/patients', { params });
  },
  detail(userId) {
    return request.get(`/api/doctor/patients/${userId}`);
  }
};
