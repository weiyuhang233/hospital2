package cn.js.ccit.hospital.service;

import cn.js.ccit.hospital.domain.entity.Drug;
import cn.js.ccit.hospital.service.dto.DrugRequest;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

public interface DrugService {
    Page<Drug> page(String keyword, Boolean enabled, long pageNo, long pageSize);

    Long create(DrugRequest request);

    void update(Long id, DrugRequest request);

    void changeEnabled(Long id, Boolean enabled);

    Drug getById(Long id);

    void delete(Long id);

    void restock(Long id, Integer qty);
}
