package com.erp.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.erp.common.PageResult;
import com.erp.entity.PrdCategory;
import com.erp.entity.PrdProduct;
import com.erp.mapper.PrdCategoryMapper;
import com.erp.mapper.PrdProductMapper;
import com.erp.service.PrdProductService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class PrdProductServiceImpl implements PrdProductService {

    private static final Logger log = LoggerFactory.getLogger(PrdProductServiceImpl.class);

    @Resource
    private PrdProductMapper prdProductMapper;

    @Resource
    private PrdCategoryMapper prdCategoryMapper;

    @Override
    public PageResult<PrdProduct> page(int pageNum, int pageSize, Long categoryId, String keyword) {
        LambdaQueryWrapper<PrdProduct> wrapper = new LambdaQueryWrapper<>();
        if (categoryId != null) {
            wrapper.eq(PrdProduct::getCategoryId, categoryId);
        }
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like(PrdProduct::getProductName, keyword)
                    .or().like(PrdProduct::getProductCode, keyword));
        }
        wrapper.orderByDesc(PrdProduct::getCreateTime);
        Page<PrdProduct> page = prdProductMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);

        // 填充分类名称
        Map<Long, String> categoryNameMap = prdCategoryMapper.selectList(null).stream()
                .collect(Collectors.toMap(PrdCategory::getId, PrdCategory::getCategoryName, (a, b) -> a));
        for (PrdProduct product : page.getRecords()) {
            if (product.getCategoryId() != null) {
                product.setCategoryName(categoryNameMap.get(product.getCategoryId()));
            }
        }

        return PageResult.of(page.getTotal(), page.getRecords());
    }

    @Override
    @Transactional
    public void add(PrdProduct product) {
        product.setCreateTime(LocalDateTime.now());
        product.setUpdateTime(LocalDateTime.now());
        product.setStatus(1);
        prdProductMapper.insert(product);
    }

    @Override
    @Transactional
    public void update(PrdProduct product) {
        product.setUpdateTime(LocalDateTime.now());
        prdProductMapper.updateById(product);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        prdProductMapper.deleteById(id);
    }
}
