package cn.js.ccit.hospital.service.dto;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Data
public class PatientAppointmentDTO {
    private Long id;
    private String status;
    private Long scheduleId;
    private LocalDate scheduleDate;
    private String period;
    private LocalTime startTime;
    private LocalTime endTime;
    private LocalDateTime createdAt;
    private LocalDateTime signTime;
    private LocalDateTime finishTime;
}
