package com.erp.service;

import com.erp.common.PageResult;
import com.erp.entity.InvInbound;

public interface InvInboundService {
    PageResult<InvInbound> page(int pageNum, int pageSize, Long warehouseId, Long materialId, String inboundType);
    void addInbound(InvInbound inbound);
    void deleteInbound(Long id);
}
