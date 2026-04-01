import request from './request';

export default {
  page(params) {
    return request.get('/api/doctors', { params });
  },
  create(data) {
    return request.post('/api/doctors', data);
  },
  getCurrent() {
    return request.get('/api/doctors/current');
  },
  detail(id) {
    return request.get(`/api/doctors/${id}`);
  },
  delete(id) {
    return request.delete(`/api/doctors/${id}`);
  }
};
