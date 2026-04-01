package cn.js.ccit.hospital.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Mapper
public interface AdminStatsMapper {

    @Select("""
            SELECT a.status, COUNT(*) cnt
            FROM t_appointment a
            JOIN t_schedule s ON a.schedule_id = s.id
            WHERE s.schedule_date = #{date}
            GROUP BY a.status
            """)
    List<Map<String, Object>> statusDistributionByDate(@Param("date") LocalDate date);

    @Select("""
            SELECT a.status, COUNT(*) cnt
            FROM t_appointment a
            GROUP BY a.status
            """)
    List<Map<String, Object>> statusDistributionOverallAllTime();

    @Select("""
            SELECT s.schedule_date d, COUNT(*) cnt
            FROM t_appointment a
            JOIN t_schedule s ON a.schedule_id = s.id
            WHERE s.schedule_date BETWEEN #{start} AND #{end}
            GROUP BY s.schedule_date
            ORDER BY s.schedule_date
            """)
    List<Map<String, Object>> dailyTrendByDateRange(@Param("start") LocalDate start, @Param("end") LocalDate end);

    @Select("""
            SELECT COUNT(*)
            FROM t_appointment a
            JOIN t_schedule s ON a.schedule_id = s.id
            WHERE s.schedule_date BETWEEN #{start} AND #{end}
            """)
    long countByDateRange(@Param("start") LocalDate start, @Param("end") LocalDate end);

    @Select("""
            SELECT COUNT(*)
            FROM t_appointment a
            JOIN t_schedule s ON a.schedule_id = s.id
            WHERE a.status = 'COMPLETED'
              AND s.schedule_date BETWEEN #{start} AND #{end}
            """)
    long countCompletedByDateRange(@Param("start") LocalDate start, @Param("end") LocalDate end);

    @Select("""
            SELECT d.id id, d.name name, COUNT(*) cnt
            FROM t_appointment a
            JOIN t_doctor d ON a.doctor_id = d.id
            JOIN t_schedule s ON a.schedule_id = s.id
            WHERE s.schedule_date BETWEEN #{start} AND #{end}
            GROUP BY d.id, d.name
            ORDER BY cnt DESC
            LIMIT #{limit}
            """)
    List<Map<String, Object>> topDoctors(@Param("start") LocalDate start, @Param("end") LocalDate end, @Param("limit") int limit);

    @Select("""
            SELECT dp.id id, dp.name name, COUNT(*) cnt
            FROM t_appointment a
            JOIN t_dept dp ON a.dept_id = dp.id
            JOIN t_schedule s ON a.schedule_id = s.id
            WHERE s.schedule_date BETWEEN #{start} AND #{end}
            GROUP BY dp.id, dp.name
            ORDER BY cnt DESC
            LIMIT #{limit}
            """)
    List<Map<String, Object>> topDepts(@Param("start") LocalDate start, @Param("end") LocalDate end, @Param("limit") int limit);
}
