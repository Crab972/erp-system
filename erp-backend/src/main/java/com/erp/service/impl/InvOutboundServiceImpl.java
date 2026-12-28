package com.erp.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.erp.common.PageResult;
import com.erp.entity.InvInventory;
import com.erp.entity.InvOutbound;
import com.erp.mapper.InvInventoryMapper;
import com.erp.mapper.InvOutboundMapper;
import com.erp.service.InvOutboundService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
public class InvOutboundServiceImpl implements InvOutboundService {

    private static final Logger log = LoggerFactory.getLogger(InvOutboundServiceImpl.class);

    @Resource
    private InvOutboundMapper invOutboundMapper;

    @Resource
    private InvInventoryMapper invInventoryMapper;

    @Override
    public PageResult<InvOutbound> page(int pageNum, int pageSize, Long warehouseId, Long materialId, String outboundType) {
        LambdaQueryWrapper<InvOutbound> wrapper = new LambdaQueryWrapper<>();
        if (warehouseId != null) {
            wrapper.eq(InvOutbound::getWarehouseId, warehouseId);
        }
        if (materialId != null) {
            wrapper.eq(InvOutbound::getMaterialId, materialId);
        }
        if (outboundType != null && !outboundType.isEmpty()) {
            wrapper.eq(InvOutbound::getOutboundType, outboundType);
        }
        wrapper.orderByDesc(InvOutbound::getCreateTime);
        Page<InvOutbound> page = invOutboundMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
        return PageResult.of(page.getTotal(), page.getRecords());
    }

    @Override
    @Transactional
    public void addOutbound(InvOutbound outbound) {
        if (outbound.getOutboundType() == null || outbound.getOutboundType().isEmpty()) {
            outbound.setOutboundType("生产领料");
        }
        LambdaQueryWrapper<InvInventory> inventoryWrapper = new LambdaQueryWrapper<>();
        inventoryWrapper.eq(InvInventory::getWarehouseId, outbound.getWarehouseId())
                .eq(InvInventory::getMaterialId, outbound.getMaterialId());
        if (outbound.getProductId() != null) {
            inventoryWrapper.eq(InvInventory::getProductId, outbound.getProductId());
        } else {
            inventoryWrapper.isNull(InvInventory::getProductId);
        }
        InvInventory inventory = invInventoryMapper.selectOne(inventoryWrapper);

        if (inventory == null) {
            throw new IllegalArgumentException("库存记录不存在，无法出库");
        }

        BigDecimal locked = inventory.getLockedQuantity() != null ? inventory.getLockedQuantity() : BigDecimal.ZERO;
        BigDecimal available = inventory.getQuantity().subtract(locked);
        if (available.compareTo(outbound.getQuantity()) < 0) {
            throw new IllegalArgumentException("库存不足，当前可用量: " + available + "，出库数量: " + outbound.getQuantity());
        }

        outbound.setCreateTime(LocalDateTime.now());
        invOutboundMapper.insert(outbound);

        inventory.setQuantity(inventory.getQuantity().subtract(outbound.getQuantity()));
        inventory.setUpdateTime(LocalDateTime.now());
        invInventoryMapper.updateById(inventory);
    }

    @Override
    @Transactional
    public void deleteOutbound(Long id) {
        InvOutbound outbound = invOutboundMapper.selectById(id);
        if (outbound == null) {
            throw new IllegalArgumentException("出库记录不存在");
        }

        LambdaQueryWrapper<InvInventory> inventoryWrapper = new LambdaQueryWrapper<>();
        inventoryWrapper.eq(InvInventory::getWarehouseId, outbound.getWarehouseId())
                .eq(InvInventory::getMaterialId, outbound.getMaterialId());
        if (outbound.getProductId() != null) {
            inventoryWrapper.eq(InvInventory::getProductId, outbound.getProductId());
        } else {
            inventoryWrapper.isNull(InvInventory::getProductId);
        }
        InvInventory inventory = invInventoryMapper.selectOne(inventoryWrapper);
        if (inventory != null) {
            inventory.setQuantity(inventory.getQuantity().add(outbound.getQuantity()));
            inventory.setUpdateTime(LocalDateTime.now());
            invInventoryMapper.updateById(inventory);
        }

        invOutboundMapper.deleteById(id);
    }
}
