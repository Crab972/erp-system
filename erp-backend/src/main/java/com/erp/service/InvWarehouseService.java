package com.erp.service;

import com.erp.common.PageResult;
import com.erp.entity.InvWarehouse;

import java.util.List;

public interface InvWarehouseService {
    PageResult<InvWarehouse> page(int pageNum, int pageSize, String keyword);
    void add(InvWarehouse warehouse);
    void update(InvWarehouse warehouse);
    void delete(Long id);
    List<InvWarehouse> listEnabled();
}
