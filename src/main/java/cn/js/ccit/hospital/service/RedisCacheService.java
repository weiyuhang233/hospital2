package cn.js.ccit.hospital.service;

import cn.js.ccit.hospital.domain.entity.Dept;
import cn.js.ccit.hospital.domain.entity.Doctor;

import java.util.List;

public interface RedisCacheService {

    /**
     * 获取热门科室列表（带缓存）
     */
    List<Dept> getHotDepts();

    /**
     * 获取热门医生列表（带缓存）
     */
    List<Doctor> getHotDoctors();

    /**
     * 刷新热门科室缓存
     */
    void refreshHotDeptsCache();

    /**
     * 刷新热门医生缓存
     */
    void refreshHotDoctorsCache();
}