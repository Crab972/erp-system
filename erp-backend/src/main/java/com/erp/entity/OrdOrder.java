package com.erp.entity;

import com.baomidou.mybatisplus.annotation.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.math.BigDecimal;
import java.util.List;

@TableName("ord_order")
public class OrdOrder {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String orderNo;

    private Long customerId;

    private LocalDate orderDate;

    private LocalDate deliveryDate;

    private BigDecimal totalAmount;

    private Integer orderStatus;

    private String remark;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;

    @TableField(exist = false)
    private List<OrdOrderItem> items;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getOrderNo() {
        return orderNo;
    }

    public void setOrderNo(String orderNo) {
        this.orderNo = orderNo;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    public LocalDate getOrderDate() {
        return orderDate;
    }

    public void setOrderDate(LocalDate orderDate) {
        this.orderDate = orderDate;
    }

    public LocalDate getDeliveryDate() {
        return deliveryDate;
    }

    public void setDeliveryDate(LocalDate deliveryDate) {
        this.deliveryDate = deliveryDate;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public Integer getOrderStatus() {
        return orderStatus;
    }

    public void setOrderStatus(Integer orderStatus) {
        this.orderStatus = orderStatus;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }

    public LocalDateTime getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(LocalDateTime updateTime) {
        this.updateTime = updateTime;
    }

    public Integer getDeleted() {
        return deleted;
    }

    public void setDeleted(Integer deleted) {
        this.deleted = deleted;
    }

    public List<OrdOrderItem> getItems() {
        return items;
    }

    public void setItems(List<OrdOrderItem> items) {
        this.items = items;
    }

    /**
     * Jackson 别名：前端发送 "productItems"，后端使用 "items"
     */
    public List<OrdOrderItem> getProductItems() {
        return items;
    }

    public void setProductItems(List<OrdOrderItem> productItems) {
        this.items = productItems;
    }

    @Override
    public String toString() {
        return "OrdOrder{" +
                "id=" + id +
                "orderNo=" + orderNo +
                "customerId=" + customerId +
                "orderDate=" + orderDate +
                "deliveryDate=" + deliveryDate +
                "totalAmount=" + totalAmount +
                "orderStatus=" + orderStatus +
                "remark=" + remark +
                "createTime=" + createTime +
                "updateTime=" + updateTime +
                "deleted=" + deleted +
                '}';
    }
}
