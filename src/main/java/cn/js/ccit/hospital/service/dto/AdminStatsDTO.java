package cn.js.ccit.hospital.service.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
@Builder
public class AdminStatsDTO {

    private long todayTotal;
    private long todayPending;
    private long todaySignedIn;
    private long todayCompleted;
    private long todayCancelled;
    private long todayExpired;

    private long weekTotal;
    private long weekCompleted;

    private long monthTotal;
    private long monthCompleted;

    private Map<String, Long> todayStatusDistribution;

    private Map<String, Long> overallStatusDistribution;

    private List<DoctorStatsDTO.TrendPoint> dailyTrend;

    private List<TopItem> topDoctors;

    private List<TopItem> topDepts;

    @Data
    @Builder
    public static class TopItem {
        private Long id;
        private String name;
        private Long count;
    }
}
