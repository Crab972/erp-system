package com.erp.controller;

import com.erp.common.PageResult;
import com.erp.common.Result;
import com.erp.entity.InvWarehouse;
import com.erp.service.InvWarehouseService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import java.util.List;

@RestController
@RequestMapping("/api/inv/warehouse")
public class InvWarehouseController {

    private static final Logger log = LoggerFactory.getLogger(InvWarehouseController.class);

    @Resource
    private InvWarehouseService invWarehouseService;

    @GetMapping
    public Result<PageResult<InvWarehouse>> list(@RequestParam(defaultValue = "1") int pageNum,
                                                   @RequestParam(defaultValue = "10") int pageSize,
                                                   @RequestParam(required = false) String keyword) {
        log.info("分页查询仓库: pageNum={}, pageSize={}, keyword={}", pageNum, pageSize, keyword);
        return Result.success(invWarehouseService.page(pageNum, pageSize, keyword));
    }

    @GetMapping("/enabled")
    public Result<List<InvWarehouse>> listEnabled() {
        log.info("查询启用仓库列表");
        return Result.success(invWarehouseService.listEnabled());
    }

    @PostMapping
    public Result<Void> add(@RequestBody InvWarehouse warehouse) {
        invWarehouseService.add(warehouse);
        return Result.success();
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody InvWarehouse warehouse) {
        warehouse.setId(id);
        invWarehouseService.update(warehouse);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        invWarehouseService.delete(id);
        return Result.success();
    }
}
