package com.erp.service;

import com.erp.common.PageResult;
import com.erp.entity.CrmCustomer;

public interface CrmCustomerService {
    PageResult<CrmCustomer> page(int pageNum, int pageSize, String keyword);
    void add(CrmCustomer customer);
    void update(CrmCustomer customer);
    void delete(Long id);
}
