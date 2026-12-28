package com.erp.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.erp.entity.PrdCategory;
import com.erp.entity.PrdProduct;
import com.erp.mapper.PrdCategoryMapper;
import com.erp.mapper.PrdProductMapper;
import com.erp.service.PrdCategoryService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class PrdCategoryServiceImpl implements PrdCategoryService {

    private static final Logger log = LoggerFactory.getLogger(PrdCategoryServiceImpl.class);

    @Resource
    private PrdCategoryMapper prdCategoryMapper;

    @Resource
    private PrdProductMapper prdProductMapper;

    @Override
    public List<PrdCategory> tree() {
        LambdaQueryWrapper<PrdCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(PrdCategory::getSortOrder);
        List<PrdCategory> all = prdCategoryMapper.selectList(wrapper);
        List<PrdCategory> roots = all.stream()
                .filter(c -> c.getParentId() == null || c.getParentId() == 0)
                .collect(Collectors.toList());
        for (PrdCategory root : roots) {
            buildChildren(root, all);
        }

        // 统计各分类下的产品数量
        LambdaQueryWrapper<PrdProduct> productWrapper = new LambdaQueryWrapper<>();
        productWrapper.select(PrdProduct::getCategoryId);
        List<PrdProduct> products = prdProductMapper.selectList(productWrapper);
        Map<Long, Long> countMap = new HashMap<>();
        for (PrdProduct p : products) {
            if (p.getCategoryId() != null) {
                countMap.merge(p.getCategoryId(), 1L, Long::sum);
            }
        }
        for (PrdCategory root : roots) {
            fillProductCount(root, countMap);
        }

        return roots;
    }

    @Override
    public Map<String, Object> page(int pageNum, int pageSize) {
        Page<PrdCategory> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<PrdCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(PrdCategory::getSortOrder);
        prdCategoryMapper.selectPage(page, wrapper);
        Map<String, Object> result = new HashMap<>();
        result.put("list", page.getRecords());
        result.put("total", page.getTotal());
        return result;
    }

    private void fillProductCount(PrdCategory cat, Map<Long, Long> countMap) {
        long total = countMap.getOrDefault(cat.getId(), 0L);
        if (cat.getChildren() != null) {
            for (PrdCategory child : cat.getChildren()) {
                fillProductCount(child, countMap);
                total += child.getProductCount() != null ? child.getProductCount() : 0L;
            }
        }
        cat.setProductCount(total);
    }

    private void buildChildren(PrdCategory parent, List<PrdCategory> all) {
        List<PrdCategory> children = all.stream()
                .filter(c -> parent.getId().equals(c.getParentId()))
                .collect(Collectors.toList());
        parent.setChildren(children);
        for (PrdCategory child : children) {
            buildChildren(child, all);
        }
    }

    @Override
    @Transactional
    public void add(PrdCategory category) {
        category.setCreateTime(LocalDateTime.now());
        category.setUpdateTime(LocalDateTime.now());
        category.setStatus(1);
        prdCategoryMapper.insert(category);
    }

    @Override
    @Transactional
    public void update(PrdCategory category) {
        category.setUpdateTime(LocalDateTime.now());
        prdCategoryMapper.updateById(category);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        prdCategoryMapper.deleteById(id);
    }
}
