import request from './request';

export default {
  create(data) {
    return request.post('/api/appointments', data);
  },
  cancel(id) {
    return request.post(`/api/appointments/${id}/cancel`);
  },
  sign(id) {
    return request.post(`/api/appointments/${id}/sign`);
  },
  complete(id) {
    return request.post(`/api/appointments/${id}/complete`);
  },
  pageMy(params) {
    return request.get('/api/appointments/my', { params });
  },
  pageDoctor(params) {
    return request.get('/api/appointments/doctor', { params });
  },
  pageAdmin(params) {
    return request.get('/api/appointments/admin', { params });
  },
  getDoctorStatistics() {
    return request.get('/api/appointments/doctor/statistics');
  },
  delete(id) {
    return request.delete(`/api/appointments/${id}`);
  }
};
