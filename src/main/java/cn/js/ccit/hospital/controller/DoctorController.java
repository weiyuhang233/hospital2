package cn.js.ccit.hospital.controller;

import cn.js.ccit.hospital.common.model.ApiResponse;
import cn.js.ccit.hospital.domain.entity.Doctor;
import cn.js.ccit.hospital.service.DoctorService;
import cn.js.ccit.hospital.service.dto.DoctorListDTO;
import cn.js.ccit.hospital.service.dto.DoctorRequest;
import cn.js.ccit.hospital.service.dto.DoctorUpdateRequest;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/doctors")
@Tag(name = "医生管理")
@RequiredArgsConstructor
public class DoctorController {

    private final DoctorService doctorService;

    @GetMapping("/{id}")
    @Operation(summary = "医生详情")
    public ApiResponse<?> detail(@PathVariable Long id) {
        return ApiResponse.ok(doctorService.getDetail(id));
    }


    @GetMapping
    @Operation(summary = "分页查询医生（带头像）")
    public ApiResponse<IPage<DoctorListDTO>> page(@RequestParam(defaultValue = "1") long pageNo,
                                              @RequestParam(defaultValue = "10") long pageSize,
                                              @RequestParam(required = false) Long deptId,
                                              @RequestParam(required = false) Boolean enabled,
                                              @RequestParam(required = false) String keyword) {
        return ApiResponse.ok(doctorService.page(deptId, enabled, keyword, pageNo, pageSize));
    }

    @PostMapping
    @Operation(summary = "新增医生")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Long> create(@Valid @RequestBody DoctorRequest request) {
        return ApiResponse.ok("创建成功", doctorService.create(request));
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新医生")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> update(@PathVariable Long id, @Valid @RequestBody DoctorUpdateRequest request) {
        doctorService.update(id, request);
        return ApiResponse.ok(null);
    }

    @PutMapping("/{id}/enabled")
    @Operation(summary = "启用/停用医生")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> changeEnabled(@PathVariable Long id, @RequestParam Boolean enabled) {
        doctorService.changeEnabled(id, enabled);
        return ApiResponse.ok(null);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除医生（管理员）")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        doctorService.delete(id);
        return ApiResponse.ok(null);
    }

    @GetMapping("/current")
    @Operation(summary = "获取当前登录医生的信息")
    @PreAuthorize("hasRole('DOCTOR')")
    public ApiResponse<Doctor> getCurrent() {
        String username = org.springframework.security.core.context.SecurityContextHolder.getContext()
                .getAuthentication().getName();
        return ApiResponse.ok(doctorService.getByUsername(username));
    }
}
