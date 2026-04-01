import request from './request';

export default {
  upsert(data) {
    return request.post('/api/records', data);
  },
  getByAppointment(appointmentId) {
    return request.get(`/api/records/appointment/${appointmentId}`);
  },
  deleteByAppointment(appointmentId) {
    return request.delete(`/api/records/appointment/${appointmentId}`);
  }
};
