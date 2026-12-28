package com.erp.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.erp.common.PageResult;
import com.erp.entity.InvInbound;
import com.erp.entity.InvInventory;
import com.erp.mapper.InvInboundMapper;
import com.erp.mapper.InvInventoryMapper;
import com.erp.service.InvInboundService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
public class InvInboundServiceImpl implements InvInboundService {

    private static final Logger log = LoggerFactory.getLogger(InvInboundServiceImpl.class);

    @Resource
    private InvInboundMapper invInboundMapper;

    @Resource
    private InvInventoryMapper invInventoryMapper;

    @Override
    public PageResult<InvInbound> page(int pageNum, int pageSize, Long warehouseId, Long materialId, String inboundType) {
        LambdaQueryWrapper<InvInbound> wrapper = new LambdaQueryWrapper<>();
        if (warehouseId != null) {
            wrapper.eq(InvInbound::getWarehouseId, warehouseId);
        }
        if (materialId != null) {
            wrapper.eq(InvInbound::getMaterialId, materialId);
        }
        if (inboundType != null && !inboundType.isEmpty()) {
            wrapper.eq(InvInbound::getInboundType, inboundType);
        }
        wrapper.orderByDesc(InvInbound::getCreateTime);
        Page<InvInbound> page = invInboundMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
        return PageResult.of(page.getTotal(), page.getRecords());
    }

    @Override
    @Transactional
    public void addInbound(InvInbound inbound) {
        if (inbound.getInboundType() == null || inbound.getInboundType().isEmpty()) {
            inbound.setInboundType("采购入库");
        }
        inbound.setCreateTime(LocalDateTime.now());
        invInboundMapper.insert(inbound);

        LambdaQueryWrapper<InvInventory> inventoryWrapper = new LambdaQueryWrapper<>();
        inventoryWrapper.eq(InvInventory::getWarehouseId, inbound.getWarehouseId())
                .eq(InvInventory::getMaterialId, inbound.getMaterialId());
        if (inbound.getProductId() != null) {
            inventoryWrapper.eq(InvInventory::getProductId, inbound.getProductId());
        } else {
            inventoryWrapper.isNull(InvInventory::getProductId);
        }
        InvInventory inventory = invInventoryMapper.selectOne(inventoryWrapper);

        if (inventory != null) {
            inventory.setQuantity(inventory.getQuantity().add(inbound.getQuantity()));
            inventory.setUpdateTime(LocalDateTime.now());
            invInventoryMapper.updateById(inventory);
        } else {
            InvInventory newInventory = new InvInventory();
            newInventory.setWarehouseId(inbound.getWarehouseId());
            newInventory.setMaterialId(inbound.getMaterialId());
            newInventory.setProductId(inbound.getProductId());
            newInventory.setQuantity(inbound.getQuantity());
            newInventory.setLockedQuantity(BigDecimal.ZERO);
            newInventory.setCreateTime(LocalDateTime.now());
            newInventory.setUpdateTime(LocalDateTime.now());
            invInventoryMapper.insert(newInventory);
        }
    }

    @Override
    @Transactional
    public void deleteInbound(Long id) {
        InvInbound inbound = invInboundMapper.selectById(id);
        if (inbound == null) {
            throw new IllegalArgumentException("入库记录不存在");
        }

        LambdaQueryWrapper<InvInventory> inventoryWrapper = new LambdaQueryWrapper<>();
        inventoryWrapper.eq(InvInventory::getWarehouseId, inbound.getWarehouseId())
                .eq(InvInventory::getMaterialId, inbound.getMaterialId());
        if (inbound.getProductId() != null) {
            inventoryWrapper.eq(InvInventory::getProductId, inbound.getProductId());
        } else {
            inventoryWrapper.isNull(InvInventory::getProductId);
        }
        InvInventory inventory = invInventoryMapper.selectOne(inventoryWrapper);
        if (inventory != null) {
            BigDecimal newQuantity = inventory.getQuantity().subtract(inbound.getQuantity());
            if (newQuantity.compareTo(BigDecimal.ZERO) < 0) {
                newQuantity = BigDecimal.ZERO;
            }
            inventory.setQuantity(newQuantity);
            inventory.setUpdateTime(LocalDateTime.now());
            invInventoryMapper.updateById(inventory);
        }

        invInboundMapper.deleteById(id);
    }
}
