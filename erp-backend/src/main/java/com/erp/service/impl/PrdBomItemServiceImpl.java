package com.erp.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.erp.entity.PrdBomItem;
import com.erp.mapper.PrdBomItemMapper;
import com.erp.service.PrdBomItemService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class PrdBomItemServiceImpl implements PrdBomItemService {

    private static final Logger log = LoggerFactory.getLogger(PrdBomItemServiceImpl.class);

    @Resource
    private PrdBomItemMapper prdBomItemMapper;

    @Override
    public List<PrdBomItem> getByBomId(Long bomId) {
        LambdaQueryWrapper<PrdBomItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PrdBomItem::getBomId, bomId);
        return prdBomItemMapper.selectList(wrapper);
    }

    @Override
    @Transactional
    public void add(PrdBomItem item) {
        item.setCreateTime(LocalDateTime.now());
        item.setUpdateTime(LocalDateTime.now());
        prdBomItemMapper.insert(item);
    }

    @Override
    @Transactional
    public void update(PrdBomItem item) {
        item.setUpdateTime(LocalDateTime.now());
        prdBomItemMapper.updateById(item);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        prdBomItemMapper.deleteById(id);
    }
}
