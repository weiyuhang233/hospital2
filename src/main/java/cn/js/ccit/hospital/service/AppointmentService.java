package cn.js.ccit.hospital.service;

import cn.js.ccit.hospital.domain.entity.Appointment;
import cn.js.ccit.hospital.domain.enums.AppointmentStatus;
import cn.js.ccit.hospital.service.dto.AppointmentCreateRequest;
import cn.js.ccit.hospital.service.dto.DoctorStatisticsDTO;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

public interface AppointmentService {

    Long create(AppointmentCreateRequest request, String username);

    void cancel(Long id, String username);

    void signIn(Long id, String username);

    void complete(Long id, String username);

    Page<Appointment> pageMy(long pageNo, long pageSize, String username);

    Page<Appointment> pageForDoctor(long pageNo, long pageSize, String doctorUsername, Long scheduleId, AppointmentStatus status);

    Page<Appointment> pageForAdmin(long pageNo, long pageSize, Long doctorId, Long userId, AppointmentStatus status);

    void expireOverdue();

    DoctorStatisticsDTO getDoctorStatistics(String doctorUsername);

    void deleteByAdmin(Long id, String adminUsername);
}
