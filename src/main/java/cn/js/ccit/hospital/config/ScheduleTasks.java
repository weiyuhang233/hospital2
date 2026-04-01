package cn.js.ccit.hospital.config;

import cn.js.ccit.hospital.service.AppointmentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class ScheduleTasks {

    private final AppointmentService appointmentService;

    /**
     * 每分钟回收过期未签到的预约号源
     */
    @Scheduled(cron = "0 * * * * ?")
    public void expireAppointments() {
        try {
            appointmentService.expireOverdue();
        } catch (Exception ex) {
            log.error("回收过期预约失败", ex);
        }
    }
}
