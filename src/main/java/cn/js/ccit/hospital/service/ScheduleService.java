package cn.js.ccit.hospital.service;

import cn.js.ccit.hospital.domain.entity.Schedule;
import cn.js.ccit.hospital.domain.enums.ScheduleStatus;
import cn.js.ccit.hospital.service.dto.ScheduleRequest;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import java.time.LocalDate;

public interface ScheduleService {

    Page<Schedule> page(Long doctorId,
                        Long deptId,
                        LocalDate startDate,
                        LocalDate endDate,
                        String period,
                        ScheduleStatus status,
                        long pageNo,
                        long pageSize);

    Long create(ScheduleRequest request);

    void update(Long id, ScheduleRequest request);

    void changeStatus(Long id, ScheduleStatus status);

    void delete(Long id, String username);
}
