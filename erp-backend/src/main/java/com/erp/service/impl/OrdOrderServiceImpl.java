package com.erp.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.erp.common.PageResult;
import com.erp.entity.OrdOrder;
import com.erp.entity.OrdOrderItem;
import com.erp.mapper.OrdOrderItemMapper;
import com.erp.mapper.OrdOrderMapper;
import com.erp.mapper.PrdProductMapper;
import com.erp.service.OrdOrderService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class OrdOrderServiceImpl implements OrdOrderService {

    private static final Logger log = LoggerFactory.getLogger(OrdOrderServiceImpl.class);

    @Resource
    private OrdOrderMapper ordOrderMapper;

    @Resource
    private OrdOrderItemMapper ordOrderItemMapper;

    @Resource
    private PrdProductMapper prdProductMapper;

    @Override
    public PageResult<OrdOrder> page(int pageNum, int pageSize, Long customerId, Integer orderStatus,
                                      LocalDate startDate, LocalDate endDate) {
        LambdaQueryWrapper<OrdOrder> wrapper = new LambdaQueryWrapper<>();
        if (customerId != null) {
            wrapper.eq(OrdOrder::getCustomerId, customerId);
        }
        if (orderStatus != null) {
            wrapper.eq(OrdOrder::getOrderStatus, orderStatus);
        }
        if (startDate != null) {
            wrapper.ge(OrdOrder::getOrderDate, startDate);
        }
        if (endDate != null) {
            wrapper.le(OrdOrder::getOrderDate, endDate);
        }
        wrapper.orderByDesc(OrdOrder::getCreateTime);
        Page<OrdOrder> page = ordOrderMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
        return PageResult.of(page.getTotal(), page.getRecords());
    }

    @Override
    public OrdOrder getByIdWithItems(Long id) {
        OrdOrder order = ordOrderMapper.selectById(id);
        if (order == null) {
            throw new IllegalArgumentException("订单不存在");
        }
        LambdaQueryWrapper<OrdOrderItem> itemWrapper = new LambdaQueryWrapper<>();
        itemWrapper.eq(OrdOrderItem::getOrderId, id);
        List<OrdOrderItem> items = ordOrderItemMapper.selectList(itemWrapper);
        order.setItems(items);
        return order;
    }

    @Override
    @Transactional
    public void addOrder(OrdOrder order) {
        if (order.getOrderNo() == null || order.getOrderNo().isBlank()) {
            order.setOrderNo("ORD" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"))
                    + String.format("%05d", System.currentTimeMillis() % 100000));
        }
        order.setCreateTime(LocalDateTime.now());
        order.setUpdateTime(LocalDateTime.now());
        if (order.getOrderStatus() == null) {
            order.setOrderStatus(0);
        }

        // 计算总金额（前端只传 quantity/unitPrice 时自动计算 totalPrice）
        List<OrdOrderItem> items = order.getItems();
        BigDecimal totalAmount = BigDecimal.ZERO;
        if (items != null && !items.isEmpty()) {
            for (OrdOrderItem item : items) {
                if (item.getTotalPrice() == null && item.getQuantity() != null && item.getUnitPrice() != null) {
                    item.setTotalPrice(item.getQuantity().multiply(item.getUnitPrice()));
                }
                if (item.getTotalPrice() != null) {
                    totalAmount = totalAmount.add(item.getTotalPrice());
                }
            }
        }
        order.setTotalAmount(totalAmount);

        ordOrderMapper.insert(order);

        // 批量插入订单明细
        if (items != null && !items.isEmpty()) {
            for (OrdOrderItem item : items) {
                item.setOrderId(order.getId());
                item.setCreateTime(LocalDateTime.now());
                if (item.getProductName() == null && item.getProductId() != null) {
                    var product = prdProductMapper.selectById(item.getProductId());
                    if (product != null) {
                        item.setProductName(product.getProductName());
                    }
                }
                ordOrderItemMapper.insert(item);
            }
        }
    }

    @Override
    @Transactional
    public void updateOrder(OrdOrder order) {
        order.setUpdateTime(LocalDateTime.now());

        // 重新计算总金额（前端只传 quantity/unitPrice 时自动计算 totalPrice）
        List<OrdOrderItem> items = order.getItems();
        BigDecimal totalAmount = BigDecimal.ZERO;
        if (items != null && !items.isEmpty()) {
            for (OrdOrderItem item : items) {
                if (item.getTotalPrice() == null && item.getQuantity() != null && item.getUnitPrice() != null) {
                    item.setTotalPrice(item.getQuantity().multiply(item.getUnitPrice()));
                }
                if (item.getTotalPrice() != null) {
                    totalAmount = totalAmount.add(item.getTotalPrice());
                }
            }
        }
        order.setTotalAmount(totalAmount);

        ordOrderMapper.updateById(order);

        // 先删旧明细再插入新明细
        LambdaQueryWrapper<OrdOrderItem> deleteWrapper = new LambdaQueryWrapper<>();
        deleteWrapper.eq(OrdOrderItem::getOrderId, order.getId());
        ordOrderItemMapper.delete(deleteWrapper);

        if (items != null && !items.isEmpty()) {
            for (OrdOrderItem item : items) {
                item.setId(null);
                item.setOrderId(order.getId());
                item.setCreateTime(LocalDateTime.now());
                if (item.getProductName() == null && item.getProductId() != null) {
                    var product = prdProductMapper.selectById(item.getProductId());
                    if (product != null) {
                        item.setProductName(product.getProductName());
                    }
                }
                ordOrderItemMapper.insert(item);
            }
        }
    }

    @Override
    @Transactional
    public void deleteOrder(Long id) {
        // 逻辑删除订单
        ordOrderMapper.deleteById(id);

        // 物理删除明细
        LambdaQueryWrapper<OrdOrderItem> deleteWrapper = new LambdaQueryWrapper<>();
        deleteWrapper.eq(OrdOrderItem::getOrderId, id);
        ordOrderItemMapper.delete(deleteWrapper);
    }

    @Override
    @Transactional
    public void updateStatus(Long id, Integer orderStatus) {
        OrdOrder order = new OrdOrder();
        order.setId(id);
        order.setOrderStatus(orderStatus);
        order.setUpdateTime(LocalDateTime.now());
        ordOrderMapper.updateById(order);
    }
}
