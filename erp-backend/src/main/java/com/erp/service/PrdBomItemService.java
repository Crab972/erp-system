package com.erp.service;

import com.erp.entity.PrdBomItem;
import java.util.List;

public interface PrdBomItemService {
    List<PrdBomItem> getByBomId(Long bomId);
    void add(PrdBomItem item);
    void update(PrdBomItem item);
    void delete(Long id);
}
