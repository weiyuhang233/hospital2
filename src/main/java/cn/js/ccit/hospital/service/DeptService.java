package cn.js.ccit.hospital.service;

import cn.js.ccit.hospital.domain.entity.Dept;
import cn.js.ccit.hospital.service.dto.DeptRequest;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

public interface DeptService {
    Page<Dept> page(String name, Boolean enabled, long pageNo, long pageSize);

    Long create(DeptRequest request);

    void update(Long id, DeptRequest request);

    void changeEnabled(Long id, Boolean enabled);
}
