package cn.js.ccit.hospital.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Mapper
public interface AppointmentStatsMapper {

    /**
     * 今日预约总数（按排班日期统计）
     */
    @Select("""
            SELECT COUNT(*)
            FROM t_appointment a
            JOIN t_schedule s ON a.schedule_id = s.id
            WHERE a.doctor_id = #{doctorId}
              AND s.schedule_date = #{date}
            """)
    long countTodayAll(@Param("doctorId") Long doctorId, @Param("date") LocalDate date);

    /**
     * 今日状态分布（按排班日期统计）
     */
    @Select("""
            SELECT a.status, COUNT(*) cnt
            FROM t_appointment a
            JOIN t_schedule s ON a.schedule_id = s.id
            WHERE a.doctor_id = #{doctorId}
              AND s.schedule_date = #{date}
            GROUP BY a.status
            """)
    List<Map<String, Object>> statusDistribution(@Param("doctorId") Long doctorId, @Param("date") LocalDate date);

    /**
     * 今日时间段分布（按排班日期统计）
     */
    @Select("""
            SELECT s.period, COUNT(*) cnt
            FROM t_appointment a
            JOIN t_schedule s ON a.schedule_id = s.id
            WHERE a.doctor_id = #{doctorId}
              AND s.schedule_date = #{date}
            GROUP BY s.period
            """)
    List<Map<String, Object>> periodDistribution(@Param("doctorId") Long doctorId, @Param("date") LocalDate date);

    /**
     * 近 7 天趋势（按排班日期统计）
     */
    @Select("""
            SELECT s.schedule_date d, COUNT(*) cnt
            FROM t_appointment a
            JOIN t_schedule s ON a.schedule_id = s.id
            WHERE a.doctor_id = #{doctorId}
              AND s.schedule_date BETWEEN #{start} AND #{end}
            GROUP BY s.schedule_date
            ORDER BY s.schedule_date
            """)
    List<Map<String, Object>> dailyTrend(@Param("doctorId") Long doctorId,
                                         @Param("start") LocalDate start,
                                         @Param("end") LocalDate end);

    // overall versions (without doctor filter)

    @Select("SELECT COUNT(*) FROM t_appointment")
    long countAllOverall();

    @Select("SELECT status, COUNT(*) cnt FROM t_appointment GROUP BY status")
    List<Map<String, Object>> statusDistributionOverallAllTime();

    @Select("""
            SELECT s.period, COUNT(*) cnt
            FROM t_appointment a
            JOIN t_schedule s ON a.schedule_id = s.id
            GROUP BY s.period
            """)
    List<Map<String, Object>> periodDistributionOverallAllTime();

    @Select("""
            SELECT s.schedule_date d, COUNT(*) cnt
            FROM t_appointment a
            JOIN t_schedule s ON a.schedule_id = s.id
            WHERE s.schedule_date BETWEEN #{start} AND #{end}
            GROUP BY s.schedule_date
            ORDER BY s.schedule_date
            """)
    List<Map<String, Object>> dailyTrendOverall(@Param("start") LocalDate start,
                                                @Param("end") LocalDate end);

    /**
     * 统计指定时间范围内的总预约数
     */
    @Select("""
            SELECT COUNT(*)
            FROM t_appointment a
            JOIN t_schedule s ON a.schedule_id = s.id
            WHERE a.doctor_id = #{doctorId}
              AND s.schedule_date BETWEEN #{start} AND #{end}
            """)
    long countByDateRange(@Param("doctorId") Long doctorId, @Param("start") LocalDate start, @Param("end") LocalDate end);

    /**
     * 统计指定时间范围内已完成的预约数
     */
    @Select("""
            SELECT COUNT(*)
            FROM t_appointment a
            JOIN t_schedule s ON a.schedule_id = s.id
            WHERE a.doctor_id = #{doctorId}
              AND a.status = 'COMPLETED'
              AND s.schedule_date BETWEEN #{start} AND #{end}
            """)
    long countCompletedByDateRange(@Param("doctorId") Long doctorId, @Param("start") LocalDate start, @Param("end") LocalDate end);
}
