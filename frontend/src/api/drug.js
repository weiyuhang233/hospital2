import request from './request';

export default {
  page(params) {
    return request.get('/api/drugs', { params });
  },
  create(data) {
    return request.post('/api/drugs', data);
  },
  update(id, data) {
    return request.put(`/api/drugs/${id}`, data);
  },
  changeEnabled(id, enabled) {
    return request.put(`/api/drugs/${id}/enabled`, null, { params: { enabled } });
  },
  detail(id) {
    return request.get(`/api/drugs/${id}`);
  },
  delete(id) {
    return request.delete(`/api/drugs/${id}`);
  },
  restock(id, qty) {
    return request.post(`/api/drugs/${id}/restock`, { qty });
  }
};
