package cn.js.ccit.hospital.service.impl;

import cn.js.ccit.hospital.domain.entity.Doctor;
import cn.js.ccit.hospital.mapper.AdminStatsMapper;
import cn.js.ccit.hospital.mapper.AppointmentStatsMapper;
import cn.js.ccit.hospital.service.DoctorService;
import cn.js.ccit.hospital.service.StatsService;
import cn.js.ccit.hospital.service.dto.AdminStatsDTO;
import cn.js.ccit.hospital.service.dto.DoctorStatsDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class StatsServiceImpl implements StatsService {
    private final AppointmentStatsMapper statsMapper;
    private final DoctorService doctorService;
    private final AdminStatsMapper adminStatsMapper;

    @Override
    public DoctorStatsDTO doctorStats(String username) {
        Doctor doc = doctorService.getByUsername(username);
        Long docId = doc.getId();
        LocalDate today = LocalDate.now();

        long todayTotal = statsMapper.countTodayAll(docId, today);
        Map<String, Long> statusMap = listMapToKV(statsMapper.statusDistribution(docId, today));
        Map<String, Long> periodMap = listMapToKV(statsMapper.periodDistribution(docId, today));

        long todayPending = statusMap.getOrDefault("PENDING", 0L);
        long todaySignedIn = statusMap.getOrDefault("SIGNED_IN", 0L);
        long todayCompleted = statusMap.getOrDefault("COMPLETED", 0L);
        long todayCancelled = statusMap.getOrDefault("CANCELLED", 0L);

        LocalDate startOfWeek = today.with(DayOfWeek.MONDAY);
        LocalDate endOfWeek = today.with(DayOfWeek.SUNDAY);
        long weekTotal = statsMapper.countByDateRange(docId, startOfWeek, endOfWeek);
        long weekCompleted = statsMapper.countCompletedByDateRange(docId, startOfWeek, endOfWeek);

        LocalDate startOfMonth = today.withDayOfMonth(1);
        LocalDate endOfMonth = today.withDayOfMonth(today.lengthOfMonth());
        long monthTotal = statsMapper.countByDateRange(docId, startOfMonth, endOfMonth);
        long monthCompleted = statsMapper.countCompletedByDateRange(docId, startOfMonth, endOfMonth);

        List<Map<String, Object>> trendRaw = statsMapper.dailyTrend(docId, today.minusDays(6), today);
        var trend = trendRaw.stream()
                .map(m -> DoctorStatsDTO.TrendPoint.builder()
                        .date(String.valueOf(m.get("d")))
                        .count(Long.parseLong(String.valueOf(m.get("cnt"))))
                        .build())
                .toList();

        return DoctorStatsDTO.builder()
                .todayTotal(todayTotal)
                .todayPending(todayPending)
                .todaySignedIn(todaySignedIn)
                .todayCompleted(todayCompleted)
                .todayCancelled(todayCancelled)
                .weekTotal(weekTotal)
                .weekCompleted(weekCompleted)
                .monthTotal(monthTotal)
                .monthCompleted(monthCompleted)
                .statusDistribution(statusMap)
                .periodDistribution(periodMap)
                .dailyTrend(trend)
                .build();
    }

    @Override
    public DoctorStatsDTO overallStats() {
        long totalAppointments = statsMapper.countAllOverall();
        Map<String, Long> statusMap = listMapToKV(statsMapper.statusDistributionOverallAllTime());
        Map<String, Long> periodMap = listMapToKV(statsMapper.periodDistributionOverallAllTime());

        long totalPending = statusMap.getOrDefault("PENDING", 0L);
        long totalSignedIn = statusMap.getOrDefault("SIGNED_IN", 0L);
        long totalCompleted = statusMap.getOrDefault("COMPLETED", 0L);
        long totalCancelled = statusMap.getOrDefault("CANCELLED", 0L);

        LocalDate today = LocalDate.now();
        List<Map<String, Object>> trendRaw = statsMapper.dailyTrendOverall(today.minusDays(6), today);
        var trend = trendRaw.stream()
                .map(m -> DoctorStatsDTO.TrendPoint.builder()
                        .date(String.valueOf(m.get("d")))
                        .count(Long.parseLong(String.valueOf(m.get("cnt"))))
                        .build())
                .toList();

        return DoctorStatsDTO.builder()
                .todayTotal(totalAppointments)
                .todayPending(totalPending)
                .todaySignedIn(totalSignedIn)
                .todayCompleted(totalCompleted)
                .todayCancelled(totalCancelled)
                .statusDistribution(statusMap)
                .periodDistribution(periodMap)
                .dailyTrend(trend)
                .build();
    }

    @Override
    public AdminStatsDTO adminStats() {
        return adminStats("7d", null, null, 10);
    }

    @Override
    public AdminStatsDTO adminStats(String rangeType, String startDate, String endDate, Integer limit) {
        LocalDate today = LocalDate.now();

        Map<String, Long> todayStatusMap = listMapToKV(adminStatsMapper.statusDistributionByDate(today));

        long todayTotal = todayStatusMap.values().stream().mapToLong(Long::longValue).sum();
        long todayPending = todayStatusMap.getOrDefault("PENDING", 0L);
        long todaySignedIn = todayStatusMap.getOrDefault("SIGNED_IN", 0L);
        long todayCompleted = todayStatusMap.getOrDefault("COMPLETED", 0L);
        long todayCancelled = todayStatusMap.getOrDefault("CANCELLED", 0L);
        long todayExpired = todayStatusMap.getOrDefault("EXPIRED", 0L);

        LocalDate computedStart;
        LocalDate computedEnd;
        String rt = rangeType == null ? "7d" : rangeType.trim().toLowerCase();
        if ("30d".equals(rt)) {
            computedStart = today.minusDays(29);
            computedEnd = today;
        } else if ("custom".equals(rt)) {
            if (startDate == null || startDate.isBlank() || endDate == null || endDate.isBlank()) {
                throw new IllegalArgumentException("自定义时间范围需要传 startDate 和 endDate");
            }
            computedStart = LocalDate.parse(startDate);
            computedEnd = LocalDate.parse(endDate);
        } else {
            computedStart = today.minusDays(6);
            computedEnd = today;
        }
        if (computedStart.isAfter(computedEnd)) {
            LocalDate tmp = computedStart;
            computedStart = computedEnd;
            computedEnd = tmp;
        }

        int topLimit = (limit == null || limit <= 0) ? 10 : Math.min(limit, 50);

        long rangeTotal = adminStatsMapper.countByDateRange(computedStart, computedEnd);
        long rangeCompleted = adminStatsMapper.countCompletedByDateRange(computedStart, computedEnd);

        List<Map<String, Object>> trendRaw = adminStatsMapper.dailyTrendByDateRange(computedStart, computedEnd);
        Map<String, Long> trendMap = new HashMap<>();
        for (var m : trendRaw) {
            String d = String.valueOf(m.get("d"));
            long cnt = Long.parseLong(String.valueOf(m.get("cnt")));
            trendMap.put(d, cnt);
        }
        List<DoctorStatsDTO.TrendPoint> trend = new ArrayList<>();
        for (LocalDate d = computedStart; !d.isAfter(computedEnd); d = d.plusDays(1)) {
            String key = d.toString();
            trend.add(DoctorStatsDTO.TrendPoint.builder().date(key).count(trendMap.getOrDefault(key, 0L)).build());
        }

        List<AdminStatsDTO.TopItem> topDoctors = adminStatsMapper.topDoctors(computedStart, computedEnd, topLimit).stream()
                .map(m -> AdminStatsDTO.TopItem.builder()
                        .id(m.get("id") == null ? null : Long.parseLong(String.valueOf(m.get("id"))))
                        .name(String.valueOf(m.get("name")))
                        .count(Long.parseLong(String.valueOf(m.get("cnt"))))
                        .build())
                .toList();

        List<AdminStatsDTO.TopItem> topDepts = adminStatsMapper.topDepts(computedStart, computedEnd, topLimit).stream()
                .map(m -> AdminStatsDTO.TopItem.builder()
                        .id(m.get("id") == null ? null : Long.parseLong(String.valueOf(m.get("id"))))
                        .name(String.valueOf(m.get("name")))
                        .count(Long.parseLong(String.valueOf(m.get("cnt"))))
                        .build())
                .toList();

        Map<String, Long> overallStatusMap = listMapToKV(adminStatsMapper.statusDistributionOverallAllTime());

        return AdminStatsDTO.builder()
                .todayTotal(todayTotal)
                .todayPending(todayPending)
                .todaySignedIn(todaySignedIn)
                .todayCompleted(todayCompleted)
                .todayCancelled(todayCancelled)
                .todayExpired(todayExpired)
                .weekTotal(rangeTotal)
                .weekCompleted(rangeCompleted)
                .monthTotal(rangeTotal)
                .monthCompleted(rangeCompleted)
                .todayStatusDistribution(todayStatusMap)
                .overallStatusDistribution(overallStatusMap)
                .dailyTrend(trend)
                .topDoctors(topDoctors)
                .topDepts(topDepts)
                .build();
    }

    private Map<String, Long> listMapToKV(List<Map<String, Object>> list) {
        Map<String, Long> map = new HashMap<>();
        for (var m : list) {
            Object status = m.get("status");
            Object period = m.get("period");
            Object cnt = m.get("cnt");
            Object keyObj = status != null ? status : period;
            if (keyObj == null || cnt == null) {
                continue;
            }
            String key = String.valueOf(keyObj);
            if (key.isBlank() || "null".equalsIgnoreCase(key)) {
                continue;
            }
            map.put(key, Long.parseLong(String.valueOf(cnt)));
        }
        return map;
    }
}
