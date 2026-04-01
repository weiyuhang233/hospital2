package cn.js.ccit.hospital.service.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * 医生统计数据 DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DoctorStatisticsDTO {
    // 今日统计
    private Long todayTotal;      // 今日总预约数
    private Long todayPending;    // 今日待就诊
    private Long todaySignedIn;  // 今日已签到
    private Long todayCompleted; // 今日已完成
    private Long todayCancelled; // 今日已取消

    // 本周统计
    private Long weekTotal;       // 本周总预约数
    private Long weekCompleted;   // 本周已完成

    // 本月统计
    private Long monthTotal;      // 本月总预约数
    private Long monthCompleted;  // 本月已完成

    // 状态分布（用于图表）
    private Map<String, Long> statusDistribution;

    // 时间段分布（用于图表）
    private Map<String, Long> periodDistribution;
}
