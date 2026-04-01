package cn.js.ccit.hospital.service.impl;

import cn.js.ccit.hospital.common.exception.BusinessException;
import cn.js.ccit.hospital.domain.entity.Role;
import cn.js.ccit.hospital.domain.entity.StudentProfile;
import cn.js.ccit.hospital.domain.entity.TeacherProfile;
import cn.js.ccit.hospital.domain.entity.User;
import cn.js.ccit.hospital.domain.entity.UserDetail;
import cn.js.ccit.hospital.domain.entity.UserRole;
import cn.js.ccit.hospital.mapper.RoleMapper;
import cn.js.ccit.hospital.mapper.StudentProfileMapper;
import cn.js.ccit.hospital.mapper.TeacherProfileMapper;
import cn.js.ccit.hospital.mapper.UserDetailMapper;
import cn.js.ccit.hospital.mapper.UserMapper;
import cn.js.ccit.hospital.mapper.UserRoleMapper;
import cn.js.ccit.hospital.security.JwtUtil;
import cn.js.ccit.hospital.service.UserService;
import cn.js.ccit.hospital.service.dto.ChangePasswordRequest;
import cn.js.ccit.hospital.service.dto.LoginRequest;
import cn.js.ccit.hospital.service.dto.LoginResponse;
import cn.js.ccit.hospital.service.dto.RegisterRequest;
import cn.js.ccit.hospital.service.dto.RegisterResult;
import cn.js.ccit.hospital.service.dto.UpdateProfileRequest;
import cn.js.ccit.hospital.service.dto.UserProfileDTO;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final RoleMapper roleMapper;
    private final UserRoleMapper userRoleMapper;
    private final UserDetailMapper userDetailMapper;
    private final StudentProfileMapper studentProfileMapper;
    private final TeacherProfileMapper teacherProfileMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final AuthenticationManager authenticationManager;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public RegisterResult register(RegisterRequest request) {
        User existing = userMapper.findByUsername(request.getUsername());
        if (existing != null) {
            throw new BusinessException("用户名已存在");
        }
        if ("ADMIN".equals(request.getRoleCode())) {
            throw new BusinessException("管理员账号禁止自助注册");
        }
        Role role = roleMapper.findByCode(request.getRoleCode());
        if (role == null) {
            throw new BusinessException("角色不存在: " + request.getRoleCode());
        }
        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRealName(request.getRealName());
        user.setPhone(request.getPhone());
        user.setEnabled(true);
        userMapper.insert(user);

        UserRole userRole = new UserRole();
        userRole.setUserId(user.getId());
        userRole.setRoleId(role.getId());
        userRoleMapper.insert(userRole);

        // 根据角色创建对应的扩展档案
        if ("STUDENT".equals(request.getRoleCode())) {
            StudentProfile studentProfile = new StudentProfile();
            studentProfile.setUserId(user.getId());
            studentProfile.setStudentNo(request.getStudentNo());
            studentProfile.setGrade(request.getGrade());
            studentProfile.setMajor(request.getMajor());
            studentProfile.setClassName(request.getClassName());
            studentProfileMapper.insert(studentProfile);
        } else if ("TEACHER".equals(request.getRoleCode())) {
            TeacherProfile teacherProfile = new TeacherProfile();
            teacherProfile.setUserId(user.getId());
            teacherProfile.setTeacherNo(request.getStaffNo());
            teacherProfile.setTitle(request.getTitle());
            teacherProfile.setDepartment(request.getDepartment());
            teacherProfileMapper.insert(teacherProfile);
        }

        boolean needComplete = "DOCTOR".equals(request.getRoleCode());
        return new RegisterResult(user.getId(), needComplete);
    }

    @Override
    public LoginResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));
        SecurityContextHolder.getContext().setAuthentication(authentication);

        User user = userMapper.findByUsername(request.getUsername());
        if (user == null || Boolean.FALSE.equals(user.getEnabled())) {
            throw new BusinessException("账户不可用");
        }
        List<Role> roles = userMapper.findRolesByUserId(user.getId());
        Map<String, Object> claims = Map.of("roles", roles.stream().map(Role::getCode).toList());
        String token = jwtUtil.generateToken(user.getUsername(), claims);
        return new LoginResponse(token, buildProfile(user, roles));
    }

    @Override
    public UserProfileDTO currentProfile(String username) {
        User user = userMapper.findByUsername(username);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        List<Role> roles = userMapper.findRolesByUserId(user.getId());
        return buildProfile(user, roles);
    }

    @Override
    public User findByUsername(String username) {
        return userMapper.selectOne(new LambdaQueryWrapper<User>().eq(User::getUsername, username));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateProfile(String username, UpdateProfileRequest request) {
        User user = userMapper.findByUsername(username);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        if (request.getRealName() != null) {
            user.setRealName(request.getRealName());
        }
        if (request.getPhone() != null) {
            user.setPhone(request.getPhone());
        }
        userMapper.updateById(user);

        // 更新学生档案
        if (request.getStudentNo() != null) {
            StudentProfile studentProfile = studentProfileMapper.selectOne(
                new LambdaQueryWrapper<StudentProfile>().eq(StudentProfile::getUserId, user.getId())
            );
            if (studentProfile == null) {
                studentProfile = new StudentProfile();
                studentProfile.setUserId(user.getId());
                studentProfile.setStudentNo(request.getStudentNo());
                studentProfile.setGrade(request.getGrade());
                studentProfile.setMajor(request.getMajor());
                studentProfile.setClassName(request.getClassName());
                studentProfileMapper.insert(studentProfile);
            } else {
                studentProfile.setStudentNo(request.getStudentNo());
                studentProfile.setGrade(request.getGrade());
                studentProfile.setMajor(request.getMajor());
                studentProfile.setClassName(request.getClassName());
                studentProfileMapper.updateById(studentProfile);
            }
        }

        // 更新教师档案
        if (request.getStaffNo() != null) {
            TeacherProfile teacherProfile = teacherProfileMapper.selectOne(
                new LambdaQueryWrapper<TeacherProfile>().eq(TeacherProfile::getUserId, user.getId())
            );
            if (teacherProfile == null) {
                teacherProfile = new TeacherProfile();
                teacherProfile.setUserId(user.getId());
                teacherProfile.setTeacherNo(request.getStaffNo());
                teacherProfile.setTitle(request.getTitle());
                teacherProfile.setDepartment(request.getDepartment());
                teacherProfileMapper.insert(teacherProfile);
            } else {
                teacherProfile.setTeacherNo(request.getStaffNo());
                teacherProfile.setTitle(request.getTitle());
                teacherProfile.setDepartment(request.getDepartment());
                teacherProfileMapper.updateById(teacherProfile);
            }
        }

        UserDetail detail = userDetailMapper.findByUserId(user.getId());
        if (detail == null) {
            detail = new UserDetail();
            detail.setUserId(user.getId());
        }
        if (request.getAvatarUrl() != null) {
            detail.setAvatarUrl(request.getAvatarUrl());
        }
        if (request.getGender() != null) {
            detail.setGender(mapGenderToInt(request.getGender()));
        }
        if (request.getBirthday() != null) {
            detail.setBirthday(request.getBirthday());
        }
        if (request.getBio() != null) {
            detail.setBio(request.getBio());
        }

        if (detail.getId() == null) {
            userDetailMapper.insert(detail);
        } else {
            userDetailMapper.updateById(detail);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void changePassword(String username, ChangePasswordRequest request) {
        User user = userMapper.findByUsername(username);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        if (!passwordEncoder.matches(request.getOldPassword(), user.getPassword())) {
            throw new BusinessException("原密码错误");
        }
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userMapper.updateById(user);
    }

    private UserProfileDTO buildProfile(User user, List<Role> roles) {
        UserDetail detail = userDetailMapper.findByUserId(user.getId());
        
        // 查询学生档案
        String studentNo = null;
        if (roles.stream().anyMatch(r -> "STUDENT".equals(r.getCode()))) {
            StudentProfile studentProfile = studentProfileMapper.selectOne(
                new LambdaQueryWrapper<StudentProfile>().eq(StudentProfile::getUserId, user.getId())
            );
            if (studentProfile != null) {
                studentNo = studentProfile.getStudentNo();
            }
        }
        
        // 查询教师档案
        String staffNo = null;
        if (roles.stream().anyMatch(r -> "TEACHER".equals(r.getCode()))) {
            TeacherProfile teacherProfile = teacherProfileMapper.selectOne(
                new LambdaQueryWrapper<TeacherProfile>().eq(TeacherProfile::getUserId, user.getId())
            );
            if (teacherProfile != null) {
                staffNo = teacherProfile.getTeacherNo();
            }
        }

        return UserProfileDTO.builder()
                .id(user.getId())
                .username(user.getUsername())
                .realName(user.getRealName())
                .phone(user.getPhone())
                .studentNo(studentNo)
                .staffNo(staffNo)
                .avatarUrl(detail != null ? detail.getAvatarUrl() : null)
                .gender(detail != null ? mapGenderToString(detail.getGender()) : null)
                .birthday(detail != null ? detail.getBirthday() : null)
                .bio(detail != null ? detail.getBio() : null)
                .roles(roles.stream().map(Role::getCode).collect(Collectors.toList()))
                .build();
    }

    private Integer mapGenderToInt(String gender) {
        if (gender == null) {
            return 0;
        }
        String g = gender.trim().toUpperCase();
        if (g.isEmpty()) {
            return 0;
        }
        return switch (g) {
            case "MALE" -> 1;
            case "FEMALE" -> 2;
            default -> 0;
        };
    }

    private String mapGenderToString(Integer gender) {
        if (gender == null) {
            return "OTHER";
        }
        return switch (gender) {
            case 1 -> "MALE";
            case 2 -> "FEMALE";
            default -> "OTHER";
        };
    }
}
