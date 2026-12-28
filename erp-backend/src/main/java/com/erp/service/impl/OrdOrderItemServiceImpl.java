package com.erp.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.erp.entity.OrdOrderItem;
import com.erp.mapper.OrdOrderItemMapper;
import com.erp.service.OrdOrderItemService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.List;

@Service
public class OrdOrderItemServiceImpl implements OrdOrderItemService {

    private static final Logger log = LoggerFactory.getLogger(OrdOrderItemServiceImpl.class);

    @Resource
    private OrdOrderItemMapper ordOrderItemMapper;

    @Override
    public List<OrdOrderItem> getByOrderId(Long orderId) {
        LambdaQueryWrapper<OrdOrderItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OrdOrderItem::getOrderId, orderId);
        return ordOrderItemMapper.selectList(wrapper);
    }
}
