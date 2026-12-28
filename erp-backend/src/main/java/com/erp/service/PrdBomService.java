package com.erp.service;

import com.erp.common.PageResult;
import com.erp.entity.PrdBom;
import com.erp.entity.PrdBomItem;
import java.util.List;

public interface PrdBomService {
    PageResult<PrdBom> page(int pageNum, int pageSize, Long productId, String keyword);
    void addWithItems(PrdBom bom, List<PrdBomItem> items);
    void update(PrdBom bom);
    void delete(Long id);
    List<PrdBomItem> getItems(Long bomId);
}
