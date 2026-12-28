package com.erp.service;

import com.erp.common.PageResult;
import com.erp.entity.InvInbound;
import com.erp.entity.InvInventory;
import com.erp.entity.InvOutbound;

public interface InvInventoryService {
    PageResult<InvInventory> pageInventory(int pageNum, int pageSize, String keyword);
    void inbound(InvInbound inbound);
    void outbound(InvOutbound outbound);
}
