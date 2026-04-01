import request from './request';

export default {
  page(params) {
    const filtered = Object.fromEntries(Object.entries(params).filter(([_,v])=>v!==null&&v!==undefined&&v!==''));
    return request.get('/api/schedules', { params: filtered });
  },
  create(data) {
    return request.post('/api/schedules', data);
  },
  update(id, data) {
    return request.put(`/api/schedules/${id}`, data);
  },
  changeStatus(id, status) {
    return request.put(`/api/schedules/${id}/status`, null, { params: { status } });
  },
  delete(id) {
    return request.delete(`/api/schedules/${id}`);
  }
};
