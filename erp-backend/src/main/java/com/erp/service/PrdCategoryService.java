package com.erp.service;

import com.erp.entity.PrdCategory;
import java.util.List;
import java.util.Map;

public interface PrdCategoryService {
    List<PrdCategory> tree();
    Map<String, Object> page(int pageNum, int pageSize);
    void add(PrdCategory category);
    void update(PrdCategory category);
    void delete(Long id);
}
