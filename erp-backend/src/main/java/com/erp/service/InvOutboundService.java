package com.erp.service;

import com.erp.common.PageResult;
import com.erp.entity.InvOutbound;

public interface InvOutboundService {
    PageResult<InvOutbound> page(int pageNum, int pageSize, Long warehouseId, Long materialId, String outboundType);
    void addOutbound(InvOutbound outbound);
    void deleteOutbound(Long id);
}
