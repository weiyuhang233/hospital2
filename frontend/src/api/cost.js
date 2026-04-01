import request from './request';

export default {
  /**
   * 根据预约ID获取费用详情
   * @param {number} appointmentId 预约ID
   * @returns Promise
   */
  getByAppointmentId(appointmentId) {
    return request.get(`/api/costs/appointment/${appointmentId}`);
  }
};
