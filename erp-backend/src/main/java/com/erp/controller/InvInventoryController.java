package com.erp.controller;

import com.erp.common.PageResult;
import com.erp.common.Result;
import com.erp.entity.InvInbound;
import com.erp.entity.InvInventory;
import com.erp.entity.InvOutbound;
import com.erp.service.InvInventoryService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;

@RestController
@RequestMapping("/api/inv/inventory")
public class InvInventoryController {

    private static final Logger log = LoggerFactory.getLogger(InvInventoryController.class);

    @Resource
    private InvInventoryService invInventoryService;

    @GetMapping("/page")
    public Result<PageResult<InvInventory>> page(@RequestParam(defaultValue = "1") int pageNum,
                                                   @RequestParam(defaultValue = "9") int pageSize,
                                                   @RequestParam(required = false) String keyword) {
        log.info("分页查询库存: pageNum={}, pageSize={}, keyword={}", pageNum, pageSize, keyword);
        return Result.success(invInventoryService.pageInventory(pageNum, pageSize, keyword));
    }

    @PostMapping("/inbound")
    public Result<Void> inbound(@RequestBody InvInbound inbound) {
        log.info("入库: warehouseId={}, materialId={}, quantity={}", inbound.getWarehouseId(), inbound.getMaterialId(), inbound.getQuantity());
        try {
            invInventoryService.inbound(inbound);
            return Result.success();
        } catch (Exception e) {
            log.error("入库失败", e);
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/outbound")
    public Result<Void> outbound(@RequestBody InvOutbound outbound) {
        log.info("出库: warehouseId={}, materialId={}, quantity={}", outbound.getWarehouseId(), outbound.getMaterialId(), outbound.getQuantity());
        try {
            invInventoryService.outbound(outbound);
            return Result.success();
        } catch (Exception e) {
            log.error("出库失败", e);
            return Result.error(e.getMessage());
        }
    }
}
