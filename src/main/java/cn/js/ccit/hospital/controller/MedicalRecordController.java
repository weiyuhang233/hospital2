package cn.js.ccit.hospital.controller;

import cn.js.ccit.hospital.common.model.ApiResponse;
import cn.js.ccit.hospital.service.MedicalRecordExportService;
import cn.js.ccit.hospital.service.MedicalRecordService;
import cn.js.ccit.hospital.service.dto.MedicalRecordDTO;
import cn.js.ccit.hospital.service.dto.MedicalRecordRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/records")
@Tag(name = "病历")
@RequiredArgsConstructor
public class MedicalRecordController {

    private final MedicalRecordService medicalRecordService;
    private final MedicalRecordExportService medicalRecordExportService;

    private String currentUsername() {
        return org.springframework.security.core.context.SecurityContextHolder.getContext()
                .getAuthentication().getName();
    }

    @PostMapping
    @Operation(summary = "创建或更新病历（医生）")
    @PreAuthorize("hasRole('DOCTOR')")
    public ApiResponse<Long> upsert(@Valid @RequestBody MedicalRecordRequest request) {
        return ApiResponse.ok("保存成功", medicalRecordService.upsert(request, currentUsername()));
    }

    @GetMapping("/appointment/{appointmentId}")
    @Operation(summary = "按预约ID查询病历（含处方明细）")
    @PreAuthorize("hasAnyRole('STUDENT','TEACHER','DOCTOR','ADMIN')")
    public ApiResponse<MedicalRecordDTO> getByAppointment(@PathVariable Long appointmentId) {
        return ApiResponse.ok(medicalRecordService.getByAppointment(appointmentId, currentUsername()));
    }

    @GetMapping("/appointment/{appointmentId}/export-word")
    @Operation(summary = "导出病历Word（按预约ID）")
    @PreAuthorize("hasAnyRole('DOCTOR','ADMIN')")
    public ResponseEntity<ByteArrayResource> exportWord(@PathVariable Long appointmentId) {
        byte[] bytes = medicalRecordExportService.exportWordByAppointmentId(appointmentId, currentUsername());
        ByteArrayResource resource = new ByteArrayResource(bytes);

        String filename = "medical_record_" + appointmentId + ".docx";
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.wordprocessingml.document"))
                .contentLength(bytes.length)
                .body(resource);
    }

    @DeleteMapping("/appointment/{appointmentId}")
    @Operation(summary = "删除病历（按预约ID）")
    @PreAuthorize("hasAnyRole('DOCTOR','ADMIN')")
    public ApiResponse<Void> deleteByAppointment(@PathVariable Long appointmentId) {
        medicalRecordService.deleteByAppointment(appointmentId, currentUsername());
        return ApiResponse.ok(null);
    }
}
