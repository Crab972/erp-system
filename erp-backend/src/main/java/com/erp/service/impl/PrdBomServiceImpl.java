package com.erp.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.erp.common.PageResult;
import com.erp.entity.PrdBom;
import com.erp.entity.PrdBomItem;
import com.erp.mapper.PrdBomMapper;
import com.erp.mapper.PrdBomItemMapper;
import com.erp.service.PrdBomService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class PrdBomServiceImpl implements PrdBomService {

    private static final Logger log = LoggerFactory.getLogger(PrdBomServiceImpl.class);

    @Resource
    private PrdBomMapper prdBomMapper;

    @Resource
    private PrdBomItemMapper prdBomItemMapper;

    @Override
    public PageResult<PrdBom> page(int pageNum, int pageSize, Long productId, String keyword) {
        LambdaQueryWrapper<PrdBom> wrapper = new LambdaQueryWrapper<>();
        if (productId != null) {
            wrapper.eq(PrdBom::getProductId, productId);
        }
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like(PrdBom::getBomCode, keyword)
                    .or().like(PrdBom::getDescription, keyword));
        }
        wrapper.orderByDesc(PrdBom::getCreateTime);
        Page<PrdBom> page = prdBomMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
        return PageResult.of(page.getTotal(), page.getRecords());
    }

    @Override
    @Transactional
    public void addWithItems(PrdBom bom, List<PrdBomItem> items) {
        bom.setCreateTime(LocalDateTime.now());
        bom.setUpdateTime(LocalDateTime.now());
        prdBomMapper.insert(bom);
        if (items != null && !items.isEmpty()) {
            for (PrdBomItem item : items) {
                item.setBomId(bom.getId());
                item.setCreateTime(LocalDateTime.now());
                item.setUpdateTime(LocalDateTime.now());
                prdBomItemMapper.insert(item);
            }
        }
    }

    @Override
    @Transactional
    public void update(PrdBom bom) {
        bom.setUpdateTime(LocalDateTime.now());
        prdBomMapper.updateById(bom);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        LambdaQueryWrapper<PrdBomItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PrdBomItem::getBomId, id);
        prdBomItemMapper.delete(wrapper);
        prdBomMapper.deleteById(id);
    }

    @Override
    public List<PrdBomItem> getItems(Long bomId) {
        LambdaQueryWrapper<PrdBomItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PrdBomItem::getBomId, bomId);
        return prdBomItemMapper.selectList(wrapper);
    }
}
