package com.erp.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.erp.common.PageResult;
import com.erp.entity.PrdMaterial;
import com.erp.mapper.PrdMaterialMapper;
import com.erp.service.PrdMaterialService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
public class PrdMaterialServiceImpl implements PrdMaterialService {

    private static final Logger log = LoggerFactory.getLogger(PrdMaterialServiceImpl.class);

    @Resource
    private PrdMaterialMapper prdMaterialMapper;

    @Override
    public PageResult<PrdMaterial> page(int pageNum, int pageSize, String category, String keyword) {
        LambdaQueryWrapper<PrdMaterial> wrapper = new LambdaQueryWrapper<>();
        if (category != null && !category.isEmpty()) {
            wrapper.eq(PrdMaterial::getCategory, category);
        }
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like(PrdMaterial::getMaterialName, keyword)
                    .or().like(PrdMaterial::getMaterialCode, keyword));
        }
        wrapper.orderByDesc(PrdMaterial::getCreateTime);
        Page<PrdMaterial> page = prdMaterialMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
        return PageResult.of(page.getTotal(), page.getRecords());
    }

    @Override
    @Transactional
    public void add(PrdMaterial material) {
        material.setCreateTime(LocalDateTime.now());
        material.setUpdateTime(LocalDateTime.now());
        material.setStatus(1);
        if (material.getStockQuantity() == null) {
            material.setStockQuantity(BigDecimal.ZERO);
        }
        prdMaterialMapper.insert(material);
    }

    @Override
    @Transactional
    public void update(PrdMaterial material) {
        material.setUpdateTime(LocalDateTime.now());
        prdMaterialMapper.updateById(material);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        prdMaterialMapper.deleteById(id);
    }

    @Override
    @Transactional
    public void updateStock(Long id, BigDecimal quantity) {
        PrdMaterial material = prdMaterialMapper.selectById(id);
        if (material == null) {
            throw new IllegalArgumentException("物料不存在");
        }
        material.setStockQuantity(quantity);
        material.setUpdateTime(LocalDateTime.now());
        prdMaterialMapper.updateById(material);
    }
}
