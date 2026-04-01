package cn.js.ccit.hospital.service.impl;

import cn.js.ccit.hospital.common.exception.BusinessException;
import cn.js.ccit.hospital.domain.entity.Drug;
import cn.js.ccit.hospital.domain.entity.MedicalRecord;
import cn.js.ccit.hospital.domain.entity.PrescriptionItem;
import cn.js.ccit.hospital.mapper.DrugMapper;
import cn.js.ccit.hospital.mapper.MedicalRecordMapper;
import cn.js.ccit.hospital.mapper.PrescriptionItemMapper;
import cn.js.ccit.hospital.service.PrescriptionService;
import cn.js.ccit.hospital.service.dto.PrescriptionItemRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PrescriptionServiceImpl implements PrescriptionService {

    private final PrescriptionItemMapper prescriptionItemMapper;
    private final MedicalRecordMapper medicalRecordMapper;
    private final DrugMapper drugMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void replaceItems(Long recordId, List<PrescriptionItemRequest> items) {
        MedicalRecord record = medicalRecordMapper.selectById(recordId);
        if (record == null) {
            throw new BusinessException("病历不存在");
        }

        // 读取旧处方，用于库存回滚（编辑病历时需要做差量调整）
        List<PrescriptionItem> oldItems = prescriptionItemMapper.findByRecordId(recordId);
        if (oldItems != null) {
            for (PrescriptionItem old : oldItems) {
                Integer qty = old.getQuantity() == null ? 0 : old.getQuantity();
                if (qty > 0 && old.getDrugId() != null) {
                    drugMapper.returnStock(old.getDrugId(), qty);
                }
            }
        }

        // 删除旧明细
        prescriptionItemMapper.delete(new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<PrescriptionItem>()
                .eq(PrescriptionItem::getRecordId, recordId));

        if (items == null || items.isEmpty()) {
            return;
        }

        for (PrescriptionItemRequest req : items) {
            Drug drug = drugMapper.selectById(req.getDrugId());
            if (drug == null || Boolean.FALSE.equals(drug.getEnabled())) {
                throw new BusinessException("药品不存在或已停用: " + req.getDrugId());
            }
            Integer qty = req.getQuantity() == null ? 0 : req.getQuantity();
            if (qty <= 0) {
                throw new BusinessException("药品数量至少为1");
            }

            // 扣减库存（原子更新），库存不足则失败
            int affected = drugMapper.tryDeductStock(req.getDrugId(), qty);
            if (affected == 0) {
                Integer stock = drug.getStock();
                throw new BusinessException("药品库存不足：" + drug.getName() + "，当前库存=" + (stock == null ? 0 : stock));
            }

            PrescriptionItem pi = new PrescriptionItem();
            pi.setRecordId(recordId);
            pi.setDrugId(req.getDrugId());
            pi.setDrugNameSnapshot(drug.getName());
            pi.setQuantity(qty);
            pi.setUsageText(req.getUsageText());
            pi.setRemark(req.getRemark());
            prescriptionItemMapper.insert(pi);
        }
    }

    @Override
    public List<PrescriptionItem> listByRecordId(Long recordId) {
        return prescriptionItemMapper.findByRecordId(recordId);
    }
}
