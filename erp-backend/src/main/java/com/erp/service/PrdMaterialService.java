package com.erp.service;

import com.erp.common.PageResult;
import com.erp.entity.PrdMaterial;

public interface PrdMaterialService {
    PageResult<PrdMaterial> page(int pageNum, int pageSize, String category, String keyword);
    void add(PrdMaterial material);
    void update(PrdMaterial material);
    void delete(Long id);
    void updateStock(Long id, java.math.BigDecimal quantity);
}
