package cn.js.ccit.hospital.controller;

import cn.js.ccit.hospital.common.model.ApiResponse;
import cn.js.ccit.hospital.domain.entity.Appointment;
import cn.js.ccit.hospital.domain.enums.AppointmentStatus;
import cn.js.ccit.hospital.service.AppointmentService;
import cn.js.ccit.hospital.service.dto.AppointmentCreateRequest;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/appointments")
@Tag(name = "预约")
@RequiredArgsConstructor
public class AppointmentController {

    private final AppointmentService appointmentService;

    private String currentUsername() {
        return org.springframework.security.core.context.SecurityContextHolder.getContext()
                .getAuthentication().getName();
    }

    @PostMapping
    @Operation(summary = "创建预约")
    @PreAuthorize("hasAnyRole('STUDENT','TEACHER')")
    public ApiResponse<Long> create(@Valid @RequestBody AppointmentCreateRequest request) {
        return ApiResponse.ok("预约成功", appointmentService.create(request, currentUsername()));
    }

    @PostMapping("/{id}/cancel")
    @Operation(summary = "取消预约")
    @PreAuthorize("hasAnyRole('STUDENT','TEACHER')")
    public ApiResponse<Void> cancel(@PathVariable Long id) {
        appointmentService.cancel(id, currentUsername());
        return ApiResponse.ok(null);
    }

    @PostMapping("/{id}/sign")
    @Operation(summary = "签到")
    @PreAuthorize("hasAnyRole('STUDENT','TEACHER')")
    public ApiResponse<Void> sign(@PathVariable Long id) {
        appointmentService.signIn(id, currentUsername());
        return ApiResponse.ok(null);
    }

    @PostMapping("/{id}/complete")
    @Operation(summary = "完成预约")
    @PreAuthorize("hasAnyRole('DOCTOR','ADMIN')")
    public ApiResponse<Void> complete(@PathVariable Long id) {
        appointmentService.complete(id, currentUsername());
        return ApiResponse.ok(null);
    }

    @GetMapping("/my")
    @Operation(summary = "我的预约（分页）")
    @PreAuthorize("hasAnyRole('STUDENT','TEACHER')")
    public ApiResponse<Page<Appointment>> my(@RequestParam(defaultValue = "1") long pageNo,
                                             @RequestParam(defaultValue = "10") long pageSize) {
        return ApiResponse.ok(appointmentService.pageMy(pageNo, pageSize, currentUsername()));
    }

    @GetMapping("/doctor")
    @Operation(summary = "医生查看预约（分页）")
    @PreAuthorize("hasRole('DOCTOR')")
    public ApiResponse<Page<Appointment>> doctorPage(@RequestParam(defaultValue = "1") long pageNo,
                                                     @RequestParam(defaultValue = "10") long pageSize,
                                                     @RequestParam(required = false) Long scheduleId,
                                                     @RequestParam(required = false) AppointmentStatus status) {
        return ApiResponse.ok(appointmentService.pageForDoctor(pageNo, pageSize, currentUsername(), scheduleId, status));
    }

    @GetMapping("/admin")
    @Operation(summary = "管理员查看预约（分页）")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Page<Appointment>> adminPage(@RequestParam(defaultValue = "1") long pageNo,
                                                    @RequestParam(defaultValue = "10") long pageSize,
                                                    @RequestParam(required = false) Long doctorId,
                                                    @RequestParam(required = false) Long userId,
                                                    @RequestParam(required = false) AppointmentStatus status) {
        return ApiResponse.ok(appointmentService.pageForAdmin(pageNo, pageSize, doctorId, userId, status));
    }

    @GetMapping("/doctor/statistics")
    @Operation(summary = "医生统计数据")
    @PreAuthorize("hasRole('DOCTOR')")
    public ApiResponse<cn.js.ccit.hospital.service.dto.DoctorStatisticsDTO> doctorStatistics() {
        return ApiResponse.ok(appointmentService.getDoctorStatistics(currentUsername()));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除预约（管理员）")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        appointmentService.deleteByAdmin(id, currentUsername());
        return ApiResponse.ok(null);
    }
}
