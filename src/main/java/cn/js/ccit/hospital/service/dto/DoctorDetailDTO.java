package cn.js.ccit.hospital.service.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
@Builder
public class DoctorDetailDTO {
    private Long id;
    private String realName;
    private String avatarUrl;
    private String title;
    private String intro;
    private Long deptId;
    private String deptName;
    private List<ScheduleDTO> schedules;

    @Data
    @Builder
    public static class ScheduleDTO {
        private Long id;
        private LocalDate date;
        private String period;
        private Integer remain;
    }
}