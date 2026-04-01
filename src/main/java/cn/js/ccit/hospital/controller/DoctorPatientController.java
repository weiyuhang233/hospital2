package cn.js.ccit.hospital.controller;

import cn.js.ccit.hospital.common.model.ApiResponse;
import cn.js.ccit.hospital.service.PatientService;
import cn.js.ccit.hospital.service.dto.PatientDTO;
import cn.js.ccit.hospital.service.dto.PatientDetailDTO;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/doctor/patients")
@Tag(name = "医生-患者管理")
@RequiredArgsConstructor
public class DoctorPatientController {

    private final PatientService patientService;

    private String currentUsername() {
        return org.springframework.security.core.context.SecurityContextHolder.getContext()
                .getAuthentication().getName();
    }

    @GetMapping
    @Operation(summary = "医生分页查询患者")
    @PreAuthorize("hasRole('DOCTOR')")
    public ApiResponse<Page<PatientDTO>> page(@RequestParam(defaultValue = "1") long pageNo,
                                              @RequestParam(defaultValue = "10") long pageSize,
                                              @RequestParam(required = false) String keyword) {
        return ApiResponse.ok(patientService.pagePatients(pageNo, pageSize, keyword, currentUsername()));
    }

    @GetMapping("/{userId}")
    @Operation(summary = "医生查看患者详情（含历史预约/病历）")
    @PreAuthorize("hasRole('DOCTOR')")
    public ApiResponse<PatientDetailDTO> detail(@PathVariable Long userId) {
        return ApiResponse.ok(patientService.getPatientDetail(userId, currentUsername()));
    }
}
