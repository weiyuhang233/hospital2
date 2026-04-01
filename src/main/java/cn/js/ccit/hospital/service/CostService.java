package cn.js.ccit.hospital.service;

import cn.js.ccit.hospital.service.dto.AppointmentCostDTO;

public interface CostService {
    /**
     * 根据预约ID计算费用
     * @param appointmentId 预约ID
     * @param username 当前登录用户名，用于权限校验
     * @return 费用详情DTO
     */
    AppointmentCostDTO calculateCost(Long appointmentId, String username);
}
