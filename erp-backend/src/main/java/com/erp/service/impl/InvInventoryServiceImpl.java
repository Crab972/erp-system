package com.erp.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.erp.common.PageResult;
import com.erp.entity.InvInbound;
import com.erp.entity.InvInventory;
import com.erp.entity.InvOutbound;
import com.erp.mapper.InvInventoryMapper;
import com.erp.service.InvInboundService;
import com.erp.service.InvInventoryService;
import com.erp.service.InvOutboundService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;

@Service
public class InvInventoryServiceImpl implements InvInventoryService {

    private static final Logger log = LoggerFactory.getLogger(InvInventoryServiceImpl.class);

    @Resource
    private InvInventoryMapper invInventoryMapper;

    @Resource
    private InvInboundService invInboundService;

    @Resource
    private InvOutboundService invOutboundService;

    @Override
    public PageResult<InvInventory> pageInventory(int pageNum, int pageSize, String keyword) {
        Page<InvInventory> page = new Page<>(pageNum, pageSize);
        invInventoryMapper.pageWithDetail(page, keyword);
        return PageResult.of(page.getTotal(), page.getRecords());
    }

    @Override
    @Transactional
    public void inbound(InvInbound inbound) {
        invInboundService.addInbound(inbound);
    }

    @Override
    @Transactional
    public void outbound(InvOutbound outbound) {
        invOutboundService.addOutbound(outbound);
    }
}
