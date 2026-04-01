package cn.js.ccit.hospital.service.impl;

import cn.js.ccit.hospital.common.exception.BusinessException;
import cn.js.ccit.hospital.domain.entity.Dept;
import cn.js.ccit.hospital.mapper.DeptMapper;
import cn.js.ccit.hospital.service.DeptService;
import cn.js.ccit.hospital.service.dto.DeptRequest;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class DeptServiceImpl implements DeptService {

    private final DeptMapper deptMapper;

    @Override
    public Page<Dept> page(String name, Boolean enabled, long pageNo, long pageSize) {
        LambdaQueryWrapper<Dept> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(name)) {
            wrapper.like(Dept::getName, name);
        }
        if (enabled != null) {
            wrapper.eq(Dept::getEnabled, enabled);
        }
        wrapper.orderByAsc(Dept::getSort).orderByDesc(Dept::getId);
        Page<Dept> page = new Page<>(pageNo, pageSize);
        return deptMapper.selectPage(page, wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(DeptRequest request) {
        Dept existing = deptMapper.selectOne(new LambdaQueryWrapper<Dept>().eq(Dept::getName, request.getName()));
        if (existing != null) {
            throw new BusinessException("科室名称已存在");
        }
        Dept dept = new Dept();
        dept.setName(request.getName());
        dept.setDescription(request.getDescription());
        dept.setEnabled(request.getEnabled() == null ? Boolean.TRUE : request.getEnabled());
        dept.setSort(request.getSort() == null ? 0 : request.getSort());
        deptMapper.insert(dept);
        return dept.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(Long id, DeptRequest request) {
        Dept dept = deptMapper.selectById(id);
        if (dept == null) {
            throw new BusinessException("科室不存在");
        }
        Dept nameDup = deptMapper.selectOne(new LambdaQueryWrapper<Dept>()
                .eq(Dept::getName, request.getName())
                .ne(Dept::getId, id));
        if (nameDup != null) {
            throw new BusinessException("科室名称已存在");
        }
        dept.setName(request.getName());
        dept.setDescription(request.getDescription());
        if (request.getEnabled() != null) {
            dept.setEnabled(request.getEnabled());
        }
        if (request.getSort() != null) {
            dept.setSort(request.getSort());
        }
        deptMapper.updateById(dept);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void changeEnabled(Long id, Boolean enabled) {
        Dept dept = deptMapper.selectById(id);
        if (dept == null) {
            throw new BusinessException("科室不存在");
        }
        dept.setEnabled(enabled);
        deptMapper.updateById(dept);
    }
}
