package cn.js.ccit.hospital.controller;

import cn.js.ccit.hospital.common.model.ApiResponse;
import cn.js.ccit.hospital.service.StatsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/stats")
@Tag(name = "统计分析")
@RequiredArgsConstructor
public class StatsController {
    private final StatsService statsService;

    @GetMapping("/doctor")
    @Operation(summary = "医生个人统计")
    @PreAuthorize("hasRole('DOCTOR')")
    public ApiResponse<?> doctorStats() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return ApiResponse.ok(statsService.doctorStats(username));
    }

    @GetMapping("/overall")
    @Operation(summary = "全院统计（管理员）")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<?> overall() {
        return ApiResponse.ok(statsService.overallStats());
    }

    @GetMapping("/admin")
    @Operation(summary = "管理员统计总览")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<?> admin() {
        return ApiResponse.ok(statsService.adminStats());
    }

    @GetMapping("/admin/dashboard")
    @Operation(summary = "管理员统计总览（可筛选时间范围）")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<?> adminDashboard(
            @RequestParam(required = false) String rangeType,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(required = false, defaultValue = "10") Integer limit
    ) {
        return ApiResponse.ok(statsService.adminStats(rangeType, startDate, endDate, limit));
    }
}