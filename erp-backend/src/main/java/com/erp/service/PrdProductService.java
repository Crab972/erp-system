package com.erp.service;

import com.erp.common.PageResult;
import com.erp.entity.PrdProduct;

public interface PrdProductService {
    PageResult<PrdProduct> page(int pageNum, int pageSize, Long categoryId, String keyword);
    void add(PrdProduct product);
    void update(PrdProduct product);
    void delete(Long id);
}
