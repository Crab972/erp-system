package com.erp.controller;

import com.erp.common.PageResult;
import com.erp.common.Result;
import com.erp.entity.OrdOrder;
import com.erp.service.OrdOrderService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import java.time.LocalDate;
import java.util.Map;

@RestController
@RequestMapping("/api/ord/order")
public class OrdOrderController {

    private static final Logger log = LoggerFactory.getLogger(OrdOrderController.class);

    @Resource
    private OrdOrderService ordOrderService;

    @GetMapping("/page")
    public Result<PageResult<OrdOrder>> page(@RequestParam(defaultValue = "1") int pageNum,
                                               @RequestParam(defaultValue = "10") int pageSize,
                                               @RequestParam(required = false) Long customerId,
                                               @RequestParam(required = false) Integer orderStatus,
                                               @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
                                               @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        log.info("分页查询订单: pageNum={}, pageSize={}, customerId={}, orderStatus={}, startDate={}, endDate={}",
                pageNum, pageSize, customerId, orderStatus, startDate, endDate);
        return Result.success(ordOrderService.page(pageNum, pageSize, customerId, orderStatus, startDate, endDate));
    }

    @GetMapping("/{id}")
    public Result<OrdOrder> getById(@PathVariable Long id) {
        return Result.success(ordOrderService.getByIdWithItems(id));
    }

    @PostMapping
    public Result<Void> add(@RequestBody OrdOrder order) {
        ordOrderService.addOrder(order);
        return Result.success();
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody OrdOrder order) {
        order.setId(id);
        ordOrderService.updateOrder(order);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        ordOrderService.deleteOrder(id);
        return Result.success();
    }

    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestBody Map<String, Integer> data) {
        ordOrderService.updateStatus(id, data.get("orderStatus"));
        return Result.success();
    }
}
