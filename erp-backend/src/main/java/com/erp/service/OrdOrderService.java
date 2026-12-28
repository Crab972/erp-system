package com.erp.service;

import com.erp.common.PageResult;
import com.erp.entity.OrdOrder;

import java.time.LocalDate;

public interface OrdOrderService {
    PageResult<OrdOrder> page(int pageNum, int pageSize, Long customerId, Integer orderStatus,
                              LocalDate startDate, LocalDate endDate);
    OrdOrder getByIdWithItems(Long id);
    void addOrder(OrdOrder order);
    void updateOrder(OrdOrder order);
    void deleteOrder(Long id);
    void updateStatus(Long id, Integer orderStatus);
}
