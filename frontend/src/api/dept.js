import request from './request';

export default {
  page(params) {
    return request.get('/api/depts', { params });
  }
};
