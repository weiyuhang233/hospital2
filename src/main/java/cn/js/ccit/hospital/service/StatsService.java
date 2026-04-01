package cn.js.ccit.hospital.service;

import cn.js.ccit.hospital.service.dto.AdminStatsDTO;
import cn.js.ccit.hospital.service.dto.DoctorStatsDTO;

public interface StatsService {
    DoctorStatsDTO doctorStats(String username);

    DoctorStatsDTO overallStats();

    AdminStatsDTO adminStats();

    AdminStatsDTO adminStats(String rangeType, String startDate, String endDate, Integer limit);
}
