import request from './request';

export default {
  uploadAvatar(file) {
    const formData = new FormData();
    formData.append('file', file);
    return request.post('/api/profile/avatar', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    });
  }
};