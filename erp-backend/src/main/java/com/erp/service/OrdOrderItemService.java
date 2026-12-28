package com.erp.service;

import com.erp.entity.OrdOrderItem;

import java.util.List;

public interface OrdOrderItemService {
    List<OrdOrderItem> getByOrderId(Long orderId);
}
