package cn.js.ccit.hospital.service.impl;

import cn.js.ccit.hospital.domain.entity.Dept;
import cn.js.ccit.hospital.domain.entity.Doctor;
import cn.js.ccit.hospital.mapper.DeptMapper;
import cn.js.ccit.hospital.mapper.DoctorMapper;
import cn.js.ccit.hospital.service.RedisCacheService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class RedisCacheServiceImpl implements RedisCacheService {

    private final RedisTemplate<String, Object> redisTemplate;
    private final DeptMapper deptMapper;
    private final DoctorMapper doctorMapper;

    private static final String HOT_DEPT_CACHE_KEY = "hospital:hot:depts";
    private static final String HOT_DOCTOR_CACHE_KEY = "hospital:hot:doctors";
    private static final long CACHE_EXPIRE_TIME = 3600; // 1小时

    /**
     * 获取热门科室列表（带缓存）
     */
    public List<Dept> getHotDepts() {
        // 先从缓存获取
        List<Dept> depts = (List<Dept>) redisTemplate.opsForValue().get(HOT_DEPT_CACHE_KEY);
        if (depts != null) {
            return depts;
        }

        // 缓存不存在，从数据库查询
        depts = deptMapper.selectList(null);
        if (depts != null && !depts.isEmpty()) {
            // 存入缓存，设置过期时间1小时
            redisTemplate.opsForValue().set(HOT_DEPT_CACHE_KEY, depts, CACHE_EXPIRE_TIME, TimeUnit.SECONDS);
        }

        return depts;
    }

    /**
     * 获取热门医生列表（带缓存）
     */
    public List<Doctor> getHotDoctors() {
        // 先从缓存获取
        List<Doctor> doctors = (List<Doctor>) redisTemplate.opsForValue().get(HOT_DOCTOR_CACHE_KEY);
        if (doctors != null) {
            return doctors;
        }

        // 缓存不存在，从数据库查询
        doctors = doctorMapper.selectList(null);
        if (doctors != null && !doctors.isEmpty()) {
            // 存入缓存，设置过期时间1小时
            redisTemplate.opsForValue().set(HOT_DOCTOR_CACHE_KEY, doctors, CACHE_EXPIRE_TIME, TimeUnit.SECONDS);
        }

        return doctors;
    }

    /**
     * 刷新热门科室缓存
     */
    public void refreshHotDeptsCache() {
        List<Dept> depts = deptMapper.selectList(null);
        if (depts != null && !depts.isEmpty()) {
            redisTemplate.opsForValue().set(HOT_DEPT_CACHE_KEY, depts, CACHE_EXPIRE_TIME, TimeUnit.SECONDS);
        }
    }

    /**
     * 刷新热门医生缓存
     */
    public void refreshHotDoctorsCache() {
        List<Doctor> doctors = doctorMapper.selectList(null);
        if (doctors != null && !doctors.isEmpty()) {
            redisTemplate.opsForValue().set(HOT_DOCTOR_CACHE_KEY, doctors, CACHE_EXPIRE_TIME, TimeUnit.SECONDS);
        }
    }
}