package com.erp.controller;

import com.erp.common.PageResult;
import com.erp.common.Result;
import com.erp.entity.InvOutbound;
import com.erp.service.InvOutboundService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;

@RestController
@RequestMapping("/api/inv/outbound")
public class InvOutboundController {

    private static final Logger log = LoggerFactory.getLogger(InvOutboundController.class);

    @Resource
    private InvOutboundService invOutboundService;

    @GetMapping("/page")
    public Result<PageResult<InvOutbound>> page(@RequestParam(defaultValue = "1") int pageNum,
                                                  @RequestParam(defaultValue = "10") int pageSize,
                                                  @RequestParam(required = false) Long warehouseId,
                                                  @RequestParam(required = false) Long materialId,
                                                  @RequestParam(required = false) String outboundType) {
        log.info("分页查询出库: pageNum={}, pageSize={}, warehouseId={}, materialId={}, outboundType={}",
                pageNum, pageSize, warehouseId, materialId, outboundType);
        return Result.success(invOutboundService.page(pageNum, pageSize, warehouseId, materialId, outboundType));
    }

    @PostMapping
    public Result<Void> add(@RequestBody InvOutbound outbound) {
        invOutboundService.addOutbound(outbound);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        invOutboundService.deleteOutbound(id);
        return Result.success();
    }
}
