package cn.js.ccit.hospital.service;

import cn.js.ccit.hospital.domain.entity.PrescriptionItem;
import cn.js.ccit.hospital.service.dto.PrescriptionItemRequest;

import java.util.List;

public interface PrescriptionService {
    void replaceItems(Long recordId, List<PrescriptionItemRequest> items);

    List<PrescriptionItem> listByRecordId(Long recordId);
}
