package cn.js.ccit.hospital.controller;

import cn.js.ccit.hospital.common.model.ApiResponse;
import cn.js.ccit.hospital.domain.entity.Dept;
import cn.js.ccit.hospital.service.DeptService;
import cn.js.ccit.hospital.service.dto.DeptRequest;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/depts")
@Tag(name = "科室管理")
@RequiredArgsConstructor
public class DeptController {

    private final DeptService deptService;

    @GetMapping
    @Operation(summary = "分页查询科室")
    public ApiResponse<Page<Dept>> page(@RequestParam(defaultValue = "1") long pageNo,
                                        @RequestParam(defaultValue = "10") long pageSize,
                                        @RequestParam(required = false) String name,
                                        @RequestParam(required = false) Boolean enabled) {
        return ApiResponse.ok(deptService.page(name, enabled, pageNo, pageSize));
    }

    @PostMapping
    @Operation(summary = "新增科室")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Long> create(@Valid @RequestBody DeptRequest request) {
        return ApiResponse.ok("创建成功", deptService.create(request));
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新科室")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> update(@PathVariable Long id, @Valid @RequestBody DeptRequest request) {
        deptService.update(id, request);
        return ApiResponse.ok(null);
    }

    @PutMapping("/{id}/enabled")
    @Operation(summary = "启用/停用科室")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> changeEnabled(@PathVariable Long id, @RequestParam Boolean enabled) {
        deptService.changeEnabled(id, enabled);
        return ApiResponse.ok(null);
    }
}
