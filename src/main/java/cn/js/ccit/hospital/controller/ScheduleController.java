package cn.js.ccit.hospital.controller;

import cn.js.ccit.hospital.common.model.ApiResponse;
import cn.js.ccit.hospital.domain.entity.Doctor;
import cn.js.ccit.hospital.domain.entity.Schedule;
import cn.js.ccit.hospital.domain.enums.ScheduleStatus;
import cn.js.ccit.hospital.service.DoctorService;
import cn.js.ccit.hospital.service.ScheduleService;
import cn.js.ccit.hospital.service.dto.ScheduleRequest;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/schedules")
@Tag(name = "排班管理")
@RequiredArgsConstructor
public class ScheduleController {

    private final ScheduleService scheduleService;
    private final DoctorService doctorService;

    private boolean isDoctor(Authentication auth) {
        return auth.getAuthorities().stream().anyMatch(a -> "ROLE_DOCTOR".equals(a.getAuthority()));
    }

    private boolean isAdmin(Authentication auth) {
        return auth.getAuthorities().stream().anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
    }

    private Doctor currentDoctor(Authentication auth) {
        String username = auth.getName();
        return doctorService.getByUsername(username);
    }

    @GetMapping
    @Operation(summary = "分页查询排班")
    @PreAuthorize("hasAnyRole('ADMIN','DOCTOR','STUDENT')")
    public ApiResponse<Page<Schedule>> page(@RequestParam(defaultValue = "1") long pageNo,
                                            @RequestParam(defaultValue = "10") long pageSize,
                                            @RequestParam(required = false) Long doctorId,
                                            @RequestParam(required = false) Long deptId,
                                            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
                                            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
                                            @RequestParam(required = false) String period,
                                            @RequestParam(required = false) ScheduleStatus status) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (isDoctor(auth) && !isAdmin(auth)) {
            Doctor doc = currentDoctor(auth);
            doctorId = doc.getId();
        }
        return ApiResponse.ok(scheduleService.page(doctorId, deptId, startDate, endDate, period, status, pageNo, pageSize));
    }

    @PostMapping
    @Operation(summary = "新增排班")
    @PreAuthorize("hasAnyRole('ADMIN','DOCTOR')")
    public ApiResponse<Long> create(@Valid @RequestBody ScheduleRequest req) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        // 医生自管：强制 doctorId = 当前医生（防止越权伪造）
        if (isDoctor(auth) && !isAdmin(auth)) {
            Doctor doc = currentDoctor(auth);
            req.setDoctorId(doc.getId());
            req.setDeptId(doc.getDeptId());
        }

        Long id = scheduleService.create(req);
        return ApiResponse.ok(id);
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新排班")
    @PreAuthorize("hasAnyRole('ADMIN','DOCTOR')")
    public ApiResponse<Void> update(@PathVariable Long id, @Valid @RequestBody ScheduleRequest req) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (isDoctor(auth) && !isAdmin(auth)) {
            Doctor doc = currentDoctor(auth);
            req.setDoctorId(doc.getId());
            req.setDeptId(doc.getDeptId());
        }
        scheduleService.update(id, req);
        return ApiResponse.ok(null);
    }

    @PutMapping("/{id}/status")
    @Operation(summary = "启停排班")
    @PreAuthorize("hasAnyRole('ADMIN','DOCTOR')")
    public ApiResponse<Void> changeStatus(@PathVariable Long id,
                                          @RequestParam ScheduleStatus status) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (isDoctor(auth) && !isAdmin(auth)) {
            Doctor doc = currentDoctor(auth);
            scheduleService.changeStatus(id, status);
        } else {
            scheduleService.changeStatus(id, status);
        }
        return ApiResponse.ok(null);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除排班")
    @PreAuthorize("hasAnyRole('ADMIN','DOCTOR')")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        scheduleService.delete(id, auth.getName());
        return ApiResponse.ok(null);
    }
}
