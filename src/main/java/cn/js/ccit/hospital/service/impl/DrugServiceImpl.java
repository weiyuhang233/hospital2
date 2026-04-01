package cn.js.ccit.hospital.service.impl;

import cn.js.ccit.hospital.common.exception.BusinessException;
import cn.js.ccit.hospital.domain.entity.Drug;
import cn.js.ccit.hospital.mapper.DrugMapper;
import cn.js.ccit.hospital.mapper.PrescriptionItemMapper;
import cn.js.ccit.hospital.service.DrugService;
import cn.js.ccit.hospital.service.dto.DrugRequest;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class DrugServiceImpl implements DrugService {

    private final DrugMapper drugMapper;
    private final PrescriptionItemMapper prescriptionItemMapper;

    @Override
    public Page<Drug> page(String keyword, Boolean enabled, long pageNo, long pageSize) {
        LambdaQueryWrapper<Drug> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.like(Drug::getName, keyword).or().like(Drug::getSpec, keyword);
        }
        if (enabled != null) {
            wrapper.eq(Drug::getEnabled, enabled);
        }
        wrapper.orderByDesc(Drug::getId);
        return drugMapper.selectPage(new Page<>(pageNo, pageSize), wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(DrugRequest request) {
        Drug drug = new Drug();
        drug.setName(request.getName());
        drug.setSpec(request.getSpec());
        drug.setUnit(request.getUnit());
        drug.setPrice(request.getPrice());
        drug.setEnabled(request.getEnabled() == null ? Boolean.TRUE : request.getEnabled());
        drug.setStock(request.getStock() == null ? 100 : request.getStock());
        drugMapper.insert(drug);
        return drug.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(Long id, DrugRequest request) {
        Drug drug = drugMapper.selectById(id);
        if (drug == null) {
            throw new BusinessException("药品不存在");
        }
        drug.setName(request.getName());
        drug.setSpec(request.getSpec());
        drug.setUnit(request.getUnit());
        drug.setPrice(request.getPrice());
        if (request.getEnabled() != null) {
            drug.setEnabled(request.getEnabled());
        }
        if (request.getStock() != null) {
            drug.setStock(request.getStock());
        }
        drugMapper.updateById(drug);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void changeEnabled(Long id, Boolean enabled) {
        Drug drug = drugMapper.selectById(id);
        if (drug == null) {
            throw new BusinessException("药品不存在");
        }
        drug.setEnabled(enabled);
        drugMapper.updateById(drug);
    }

    @Override
    public Drug getById(Long id) {
        Drug drug = drugMapper.selectById(id);
        if (drug == null) {
            throw new BusinessException("药品不存在");
        }
        return drug;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        Drug drug = drugMapper.selectById(id);
        if (drug == null) {
            throw new BusinessException("药品不存在");
        }
        Long usedCount = prescriptionItemMapper.selectCount(new LambdaQueryWrapper<cn.js.ccit.hospital.domain.entity.PrescriptionItem>()
                .eq(cn.js.ccit.hospital.domain.entity.PrescriptionItem::getDrugId, id));
        if (usedCount != null && usedCount > 0) {
            throw new BusinessException("该药品已被处方使用，无法删除");
        }
        drugMapper.deleteById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void restock(Long id, Integer qty) {
        if (qty == null || qty <= 0) {
            throw new BusinessException("补货数量至少为1");
        }
        Drug drug = drugMapper.selectById(id);
        if (drug == null) {
            throw new BusinessException("药品不存在");
        }
        drugMapper.returnStock(id, qty);
    }
}
