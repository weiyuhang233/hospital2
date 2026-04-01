package cn.js.ccit.hospital.service.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
@Builder
public class DoctorStatsDTO {
    private long todayTotal;
    private long todayPending;
    private long todaySignedIn;
    private long todayCompleted;
    private long todayCancelled;

    private long weekTotal;
    private long weekCompleted;

    private long monthTotal;
    private long monthCompleted;

    private Map<String, Long> statusDistribution; // status -> count (today)
    private Map<String, Long> periodDistribution; // MORNING/AFTERNOON/EVENING -> count(today)

    private List<TrendPoint> dailyTrend; // last 7 days

    @Data
    @Builder
    public static class TrendPoint {
        private String date;
        private long count;
    }
}