package cn.js.ccit.hospital.controller;

import cn.js.ccit.hospital.common.model.ApiResponse;
import cn.js.ccit.hospital.service.CostService;
import cn.js.ccit.hospital.service.dto.AppointmentCostDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/costs")
@Tag(name = "费用")
@RequiredArgsConstructor
public class CostController {

    private final CostService costService;

    @GetMapping("/appointment/{appointmentId}")
    @Operation(summary = "获取指定预约的费用详情")
    @PreAuthorize("hasAnyRole('STUDENT','TEACHER','DOCTOR','ADMIN')")
    public ApiResponse<AppointmentCostDTO> getCostByAppointment(@PathVariable Long appointmentId) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return ApiResponse.ok(costService.calculateCost(appointmentId, username));
    }
}
