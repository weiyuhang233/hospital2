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
@RequestMapping("/api/admin/patients")
@Tag(name = "管理员-患者管理")
@RequiredArgsConstructor
public class AdminPatientController {

    private final PatientService patientService;

    @GetMapping
    @Operation(summary = "管理员分页查询患者")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Page<PatientDTO>> page(@RequestParam(defaultValue = "1") long pageNo,
                                              @RequestParam(defaultValue = "10") long pageSize,
                                              @RequestParam(required = false) String keyword) {
        return ApiResponse.ok(patientService.pageAllPatients(pageNo, pageSize, keyword));
    }

    @GetMapping("/{userId}")
    @Operation(summary = "管理员查看患者详情（含历史预约/病历）")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<PatientDetailDTO> detail(@PathVariable Long userId) {
        return ApiResponse.ok(patientService.getPatientDetailForAdmin(userId));
    }

    @DeleteMapping("/{userId}")
    @Operation(summary = "删除患者（管理员）")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> delete(@PathVariable Long userId) {
        patientService.deletePatient(userId);
        return ApiResponse.ok(null);
    }
}
