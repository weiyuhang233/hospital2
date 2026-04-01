package cn.js.ccit.hospital.controller;

import cn.js.ccit.hospital.common.model.ApiResponse;
import cn.js.ccit.hospital.domain.entity.Drug;
import cn.js.ccit.hospital.service.DrugService;
import cn.js.ccit.hospital.service.dto.DrugRequest;
import cn.js.ccit.hospital.service.dto.DrugRestockRequest;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/drugs")
@Tag(name = "药品")
@RequiredArgsConstructor
public class DrugController {

    private final DrugService drugService;

    @GetMapping
    @Operation(summary = "分页查询药品")
    @PreAuthorize("hasAnyRole('ADMIN','DOCTOR')")
    public ApiResponse<Page<Drug>> page(@RequestParam(defaultValue = "1") long pageNo,
                                        @RequestParam(defaultValue = "10") long pageSize,
                                        @RequestParam(required = false) String keyword,
                                        @RequestParam(required = false) Boolean enabled) {
        return ApiResponse.ok(drugService.page(keyword, enabled, pageNo, pageSize));
    }

    @PostMapping
    @Operation(summary = "新增药品（管理员）")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Long> create(@Valid @RequestBody DrugRequest request) {
        return ApiResponse.ok("创建成功", drugService.create(request));
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新药品（管理员）")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> update(@PathVariable Long id, @Valid @RequestBody DrugRequest request) {
        drugService.update(id, request);
        return ApiResponse.ok(null);
    }

    @PutMapping("/{id}/enabled")
    @Operation(summary = "启用/停用药品（管理员）")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> changeEnabled(@PathVariable Long id, @RequestParam Boolean enabled) {
        drugService.changeEnabled(id, enabled);
        return ApiResponse.ok(null);
    }

    @GetMapping("/{id}")
    @Operation(summary = "药品详情")
    @PreAuthorize("hasAnyRole('ADMIN','DOCTOR')")
    public ApiResponse<Drug> detail(@PathVariable Long id) {
        return ApiResponse.ok(drugService.getById(id));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除药品（管理员）")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        drugService.delete(id);
        return ApiResponse.ok(null);
    }

    @PostMapping("/{id}/restock")
    @Operation(summary = "药品补货（管理员）")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> restock(@PathVariable Long id, @Valid @RequestBody DrugRestockRequest request) {
        drugService.restock(id, request.getQty());
        return ApiResponse.ok("补货成功", null);
    }
}
