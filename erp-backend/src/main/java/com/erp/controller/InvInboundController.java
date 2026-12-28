package com.erp.controller;

import com.erp.common.PageResult;
import com.erp.common.Result;
import com.erp.entity.InvInbound;
import com.erp.service.InvInboundService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;

@RestController
@RequestMapping("/api/inv/inbound")
public class InvInboundController {

    private static final Logger log = LoggerFactory.getLogger(InvInboundController.class);

    @Resource
    private InvInboundService invInboundService;

    @GetMapping("/page")
    public Result<PageResult<InvInbound>> page(@RequestParam(defaultValue = "1") int pageNum,
                                                 @RequestParam(defaultValue = "10") int pageSize,
                                                 @RequestParam(required = false) Long warehouseId,
                                                 @RequestParam(required = false) Long materialId,
                                                 @RequestParam(required = false) String inboundType) {
        log.info("分页查询入库: pageNum={}, pageSize={}, warehouseId={}, materialId={}, inboundType={}",
                pageNum, pageSize, warehouseId, materialId, inboundType);
        return Result.success(invInboundService.page(pageNum, pageSize, warehouseId, materialId, inboundType));
    }

    @PostMapping
    public Result<Void> add(@RequestBody InvInbound inbound) {
        invInboundService.addInbound(inbound);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        invInboundService.deleteInbound(id);
        return Result.success();
    }
}
