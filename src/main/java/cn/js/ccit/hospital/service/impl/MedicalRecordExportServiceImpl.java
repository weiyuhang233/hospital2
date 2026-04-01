package cn.js.ccit.hospital.service.impl;

import cn.js.ccit.hospital.common.exception.BusinessException;
import cn.js.ccit.hospital.domain.entity.Appointment;
import cn.js.ccit.hospital.domain.entity.Dept;
import cn.js.ccit.hospital.domain.entity.Doctor;
import cn.js.ccit.hospital.domain.entity.Schedule;
import cn.js.ccit.hospital.domain.entity.StudentProfile;
import cn.js.ccit.hospital.domain.entity.User;
import cn.js.ccit.hospital.mapper.AppointmentMapper;
import cn.js.ccit.hospital.mapper.DeptMapper;
import cn.js.ccit.hospital.mapper.DoctorMapper;
import cn.js.ccit.hospital.mapper.MedicalRecordMapper;
import cn.js.ccit.hospital.mapper.ScheduleMapper;
import cn.js.ccit.hospital.mapper.StudentProfileMapper;
import cn.js.ccit.hospital.mapper.UserMapper;
import cn.js.ccit.hospital.service.MedicalRecordExportService;
import cn.js.ccit.hospital.service.MedicalRecordService;
import cn.js.ccit.hospital.service.PrescriptionService;
import cn.js.ccit.hospital.service.dto.MedicalRecordDTO;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.apache.poi.xwpf.usermodel.ParagraphAlignment;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFRun;
import org.apache.poi.xwpf.usermodel.XWPFTable;
import org.apache.poi.xwpf.usermodel.XWPFTableRow;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.time.format.DateTimeFormatter;

@Service
@RequiredArgsConstructor
public class MedicalRecordExportServiceImpl implements MedicalRecordExportService {

    private final MedicalRecordService medicalRecordService;
    private final AppointmentMapper appointmentMapper;
    private final UserMapper userMapper;
    private final DoctorMapper doctorMapper;
    private final DeptMapper deptMapper;
    private final ScheduleMapper scheduleMapper;
    private final PrescriptionService prescriptionService;
    private final MedicalRecordMapper medicalRecordMapper;
    private final StudentProfileMapper studentProfileMapper;

    @Override
    public byte[] exportWordByAppointmentId(Long appointmentId, String username) {
        MedicalRecordDTO record = medicalRecordService.getByAppointment(appointmentId, username);
        if (record == null) {
            throw new BusinessException("病历不存在");
        }

        Appointment appt = appointmentMapper.selectById(appointmentId);
        if (appt == null) {
            throw new BusinessException("预约不存在");
        }

        User patient = userMapper.selectById(record.getUserId());
        Doctor doctor = doctorMapper.selectById(record.getDoctorId());
        Dept dept = appt.getDeptId() != null ? deptMapper.selectById(appt.getDeptId()) : null;
        Schedule schedule = appt.getScheduleId() != null ? scheduleMapper.selectById(appt.getScheduleId()) : null;
        
        // 查询学生档案获取学号
        String studentNo = null;
        if (patient != null) {
            StudentProfile studentProfile = studentProfileMapper.selectOne(
                new LambdaQueryWrapper<StudentProfile>().eq(StudentProfile::getUserId, patient.getId())
            );
            if (studentProfile != null) {
                studentNo = studentProfile.getStudentNo();
            }
        }

        try (XWPFDocument doc = new XWPFDocument(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            addTitle(doc, "校园医院病历");

            addKVLine(doc, "病历 ID", String.valueOf(record.getId()));
            addKVLine(doc, "预约 ID", String.valueOf(appointmentId));

            addSectionTitle(doc, "患者信息");
            addKVLine(doc, "姓名", safe(patient != null ? patient.getRealName() : null));
            addKVLine(doc, "学号", safe(studentNo));
            addKVLine(doc, "手机号", safe(patient != null ? patient.getPhone() : null));
            addKVLine(doc, "账号", safe(patient != null ? patient.getUsername() : null));

            addSectionTitle(doc, "就诊信息");
            addKVLine(doc, "科室", safe(dept != null ? dept.getName() : null));
            addKVLine(doc, "医生", safe(doctor != null ? doctor.getName() : null));
            if (schedule != null) {
                addKVLine(doc, "就诊日期", schedule.getScheduleDate() != null ? schedule.getScheduleDate().toString() : "-");
                addKVLine(doc, "时段", safe(schedule.getPeriod()));
                String timeRange = "";
                if (schedule.getStartTime() != null && schedule.getEndTime() != null) {
                    timeRange = schedule.getStartTime().toString() + "-" + schedule.getEndTime().toString();
                }
                addKVLine(doc, "时间", safe(timeRange));
            }

            addSectionTitle(doc, "病历内容");
            addMultiline(doc, "诊断", record.getDiagnosis());
            addMultiline(doc, "建议", record.getAdvice());
            addMultiline(doc, "附件", record.getAttachments());

            addSectionTitle(doc, "处方明细");
            var items = prescriptionService.listByRecordId(record.getId());
            if (items == null || items.isEmpty()) {
                addParagraph(doc, "无");
            } else {
                XWPFTable table = doc.createTable(items.size() + 1, 4);
                XWPFTableRow header = table.getRow(0);
                header.getCell(0).setText("药品");
                header.getCell(1).setText("数量");
                header.getCell(2).setText("用法");
                header.getCell(3).setText("备注");

                for (int i = 0; i < items.size(); i++) {
                    var it = items.get(i);
                    XWPFTableRow r = table.getRow(i + 1);
                    r.getCell(0).setText(safe(it.getDrugNameSnapshot()));
                    r.getCell(1).setText(it.getQuantity() != null ? String.valueOf(it.getQuantity()) : "");
                    r.getCell(2).setText(safe(it.getUsageText()));
                    r.getCell(3).setText(safe(it.getRemark()));
                }
            }

            addParagraph(doc, "");
            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            addParagraph(doc, "导出时间：" + fmt.format(java.time.LocalDateTime.now()));

            doc.write(out);
            return out.toByteArray();
        } catch (Exception e) {
            throw new BusinessException("导出失败：" + e.getMessage());
        }
    }

    private void addTitle(XWPFDocument doc, String text) {
        XWPFParagraph p = doc.createParagraph();
        p.setAlignment(ParagraphAlignment.CENTER);
        XWPFRun r = p.createRun();
        r.setText(text);
        r.setBold(true);
        r.setFontSize(18);
        r.setFontFamily("Microsoft YaHei");
    }

    private void addSectionTitle(XWPFDocument doc, String text) {
        XWPFParagraph p = doc.createParagraph();
        p.setSpacingBefore(200);
        XWPFRun r = p.createRun();
        r.setText(text);
        r.setBold(true);
        r.setFontSize(14);
        r.setFontFamily("Microsoft YaHei");
    }

    private void addKVLine(XWPFDocument doc, String k, String v) {
        XWPFParagraph p = doc.createParagraph();
        XWPFRun r = p.createRun();
        r.setText(k + "：" + (v == null || v.isBlank() ? "-" : v));
        r.setFontSize(11);
        r.setFontFamily("Microsoft YaHei");
    }

    private void addMultiline(XWPFDocument doc, String k, String v) {
        addKVLine(doc, k, safe(v));
    }

    private void addParagraph(XWPFDocument doc, String text) {
        XWPFParagraph p = doc.createParagraph();
        XWPFRun r = p.createRun();
        r.setText(text);
        r.setFontSize(11);
        r.setFontFamily("Microsoft YaHei");
    }

    private String safe(String s) {
        if (s == null) return "-";
        String t = s.trim();
        return t.isEmpty() ? "-" : t;
    }
}
