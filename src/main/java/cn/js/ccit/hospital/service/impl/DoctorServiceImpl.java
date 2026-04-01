package cn.js.ccit.hospital.service.impl;

import cn.js.ccit.hospital.common.exception.BusinessException;
import cn.js.ccit.hospital.domain.entity.*;
import cn.js.ccit.hospital.mapper.*;
import cn.js.ccit.hospital.service.DoctorService;
import cn.js.ccit.hospital.service.UserService;
import cn.js.ccit.hospital.service.dto.DoctorDetailDTO;
import cn.js.ccit.hospital.service.dto.DoctorRequest;
import cn.js.ccit.hospital.service.dto.DoctorUpdateRequest;
import cn.js.ccit.hospital.service.dto.RegisterRequest;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 医生服务实现，包含后台管理和对外展示两种能力。
 */
@Service
@RequiredArgsConstructor
public class DoctorServiceImpl implements DoctorService {

    /** 查询医生详情时，返回未来排班天数 */
    private static final int DETAIL_DAYS = 14;

    private final DoctorMapper doctorMapper;
    private final UserMapper userMapper;
    private final DeptMapper deptMapper;
    private final UserDetailMapper userDetailMapper;
    private final ScheduleMapper scheduleMapper;
    private final AppointmentMapper appointmentMapper;
    private final MedicalRecordMapper medicalRecordMapper;
    private final UserService userService;

    /** 分页查询医生（后台 / 前台共用，补齐头像URL） */
    @Override
    public IPage<cn.js.ccit.hospital.service.dto.DoctorListDTO> page(Long deptId, Boolean enabled, String keyword, long pageNo, long pageSize) {
        LambdaQueryWrapper<Doctor> wrapper = new LambdaQueryWrapper<>();
        if (deptId != null) {
            wrapper.eq(Doctor::getDeptId, deptId);
        }
        if (enabled != null) {
            wrapper.eq(Doctor::getEnabled, enabled);
        }
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(Doctor::getName, keyword).or().like(Doctor::getTitle, keyword));
        }
        wrapper.orderByDesc(Doctor::getId);
        Page<Doctor> page = new Page<>(pageNo, pageSize);
        Page<Doctor> doctorPage = doctorMapper.selectPage(page, wrapper);

        return doctorPage.convert(d -> {
            UserDetail ud = userDetailMapper.findByUserId(d.getUserId());
            return cn.js.ccit.hospital.service.dto.DoctorListDTO.builder()
                    .id(d.getId())
                    .deptId(d.getDeptId())
                    .name(d.getName())
                    .title(d.getTitle())
                    .intro(d.getIntro())
                    .enabled(d.getEnabled())
                    .avatarUrl(ud != null ? ud.getAvatarUrl() : null)
                    .build();
        });
    }

    /** 新增医生 */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(DoctorRequest request) {
        // 1. 自动创建用户账号
        RegisterRequest registerRequest = new RegisterRequest();
        registerRequest.setUsername(request.getUsername());
        registerRequest.setPassword("123456"); // 默认密码
        registerRequest.setRealName(request.getName());
        registerRequest.setPhone(request.getPhone());
        registerRequest.setStaffNo(request.getStaffNo());
        registerRequest.setTitle(request.getTitle());
        
        // 通过 deptId 查询科室名称作为 department
        Dept dept = deptMapper.selectById(request.getDeptId());
        if (dept == null) throw new BusinessException("关联科室不存在");
        registerRequest.setDepartment(dept.getName());
        
        registerRequest.setRoleCode("DOCTOR");
        Long newUserId = userService.register(registerRequest).getUserId();

        // 2. 创建医生档案
        Doctor doctor = new Doctor();
        doctor.setUserId(newUserId);
        doctor.setDeptId(request.getDeptId());
        doctor.setDoctorJobNo(request.getStaffNo());
        doctor.setName(request.getName());
        doctor.setTitle(request.getTitle());
        doctor.setIntro(request.getIntro());
        doctor.setEnabled(request.getEnabled() == null || request.getEnabled());
        doctorMapper.insert(doctor);
        return doctor.getId();
    }

    /** 更新医生 */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(Long id, DoctorUpdateRequest request) {
        Doctor doctor = doctorMapper.selectById(id);
        if (doctor == null) throw new BusinessException("医生不存在");

        Dept dept = deptMapper.selectById(request.getDeptId());
        if (dept == null) throw new BusinessException("关联科室不存在");

        // 更新医生档案信息
        doctor.setDeptId(request.getDeptId());
        doctor.setName(request.getName());
        doctor.setTitle(request.getTitle());
        doctor.setIntro(request.getIntro());
        if (request.getEnabled() != null) {
            doctor.setEnabled(request.getEnabled());
        }
        doctorMapper.updateById(doctor);

        // 同步更新用户信息
        User user = userMapper.selectById(doctor.getUserId());
        if (user != null) {
            user.setRealName(request.getName());
            user.setPhone(request.getPhone());
            userMapper.updateById(user);
        }
        
        // 同步更新医生工号
        doctor.setDoctorJobNo(request.getStaffNo());
        doctorMapper.updateById(doctor);
    }

    /** 启停医生 */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void changeEnabled(Long id, Boolean enabled) {
        Doctor doctor = doctorMapper.selectById(id);
        if (doctor == null) throw new BusinessException("医生不存在");
        doctor.setEnabled(enabled);
        doctorMapper.updateById(doctor);
    }

    /** 医生详情（给前端学生端使用） */
    @Override
    public DoctorDetailDTO getDetail(Long id) {
        Doctor doctor = doctorMapper.selectById(id);
        if (doctor == null || Boolean.FALSE.equals(doctor.getEnabled())) {
            throw new BusinessException("医生不存在或已停用");
        }
        // 用户头像等
        UserDetail ud = userDetailMapper.findByUserId(doctor.getUserId());
        // 科室名
        Dept dept = deptMapper.selectById(doctor.getDeptId());
        // 未来排班
        LocalDate today = LocalDate.now();
        List<Schedule> list = scheduleMapper.selectList(new LambdaQueryWrapper<Schedule>()
                .eq(Schedule::getDoctorId, id)
                .ge(Schedule::getScheduleDate, today)
                .le(Schedule::getScheduleDate, today.plusDays(DETAIL_DAYS))
                .orderByAsc(Schedule::getScheduleDate));
        List<DoctorDetailDTO.ScheduleDTO> schDtos = list.stream().map(s -> DoctorDetailDTO.ScheduleDTO.builder()
                .id(s.getId())
                .date(s.getScheduleDate())
                .period(s.getPeriod())
                .remain(s.getRemainingSlots())
                .build()).collect(Collectors.toList());
        return DoctorDetailDTO.builder()
                .id(doctor.getId())
                .realName(doctor.getName())
                .avatarUrl(ud != null ? ud.getAvatarUrl() : null)
                .title(doctor.getTitle())
                .intro(doctor.getIntro())
                .deptId(dept != null ? dept.getId() : null)
                .deptName(dept != null ? dept.getName() : null)
                .schedules(schDtos)
                .build();
    }

    /** 当前登录医生快速查询 */
    @Override
    public Doctor getByUsername(String username) {
        User user = userMapper.findByUsername(username);
        if (user == null) throw new BusinessException("用户不存在");
        Doctor doctor = doctorMapper.selectOne(new LambdaQueryWrapper<Doctor>().eq(Doctor::getUserId, user.getId()));
        if (doctor == null) throw new BusinessException("医生信息不存在");
        return doctor;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        Doctor doctor = doctorMapper.selectById(id);
        if (doctor == null) throw new BusinessException("医生不存在");

        Long scheduleCnt = scheduleMapper.selectCount(new LambdaQueryWrapper<Schedule>()
                .eq(Schedule::getDoctorId, id));
        if (scheduleCnt != null && scheduleCnt > 0) {
            throw new BusinessException("该医生存在排班，无法删除");
        }

        Long apptCnt = appointmentMapper.selectCount(new LambdaQueryWrapper<Appointment>()
                .eq(Appointment::getDoctorId, id));
        if (apptCnt != null && apptCnt > 0) {
            throw new BusinessException("该医生存在预约记录，无法删除");
        }

        Long recordCnt = medicalRecordMapper.selectCount(new LambdaQueryWrapper<MedicalRecord>()
                .eq(MedicalRecord::getDoctorId, id));
        if (recordCnt != null && recordCnt > 0) {
            throw new BusinessException("该医生存在病历记录，无法删除");
        }

        doctorMapper.deleteById(id);
    }
}
