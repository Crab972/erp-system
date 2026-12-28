package com.erp.controller;

import com.erp.common.Result;
import com.erp.entity.OrdOrderItem;
import com.erp.service.OrdOrderItemService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import java.util.List;

@RestController
@RequestMapping("/api/ord/order-item")
public class OrdOrderItemController {

    private static final Logger log = LoggerFactory.getLogger(OrdOrderItemController.class);

    @Resource
    private OrdOrderItemService ordOrderItemService;

    @GetMapping("/order/{orderId}")
    public Result<List<OrdOrderItem>> getByOrderId(@PathVariable Long orderId) {
        log.info("查询订单明细: orderId={}", orderId);
        return Result.success(ordOrderItemService.getByOrderId(orderId));
    }
}
