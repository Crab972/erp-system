package com.erp.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.erp.common.PageResult;
import com.erp.entity.InvWarehouse;
import com.erp.mapper.InvWarehouseMapper;
import com.erp.service.InvWarehouseService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class InvWarehouseServiceImpl implements InvWarehouseService {

    private static final Logger log = LoggerFactory.getLogger(InvWarehouseServiceImpl.class);

    @Resource
    private InvWarehouseMapper invWarehouseMapper;

    @Override
    public PageResult<InvWarehouse> page(int pageNum, int pageSize, String keyword) {
        LambdaQueryWrapper<InvWarehouse> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like(InvWarehouse::getWarehouseName, keyword)
                    .or().like(InvWarehouse::getWarehouseCode, keyword)
                    .or().like(InvWarehouse::getManager, keyword));
        }
        wrapper.orderByDesc(InvWarehouse::getCreateTime);
        Page<InvWarehouse> page = invWarehouseMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
        return PageResult.of(page.getTotal(), page.getRecords());
    }

    @Override
    @Transactional
    public void add(InvWarehouse warehouse) {
        warehouse.setCreateTime(LocalDateTime.now());
        warehouse.setUpdateTime(LocalDateTime.now());
        if (warehouse.getStatus() == null) {
            warehouse.setStatus(1);
        }
        invWarehouseMapper.insert(warehouse);
    }

    @Override
    @Transactional
    public void update(InvWarehouse warehouse) {
        warehouse.setUpdateTime(LocalDateTime.now());
        invWarehouseMapper.updateById(warehouse);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        invWarehouseMapper.deleteById(id);
    }

    @Override
    public List<InvWarehouse> listEnabled() {
        LambdaQueryWrapper<InvWarehouse> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(InvWarehouse::getStatus, 1);
        wrapper.orderByDesc(InvWarehouse::getCreateTime);
        return invWarehouseMapper.selectList(wrapper);
    }
}
