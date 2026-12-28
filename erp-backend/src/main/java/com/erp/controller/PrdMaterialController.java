package com.erp.controller;

import com.erp.common.PageResult;
import com.erp.common.Result;
import com.erp.entity.PrdMaterial;
import com.erp.service.PrdMaterialService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/api/prd/material")
public class PrdMaterialController {

    private static final Logger log = LoggerFactory.getLogger(PrdMaterialController.class);

    @Resource
    private PrdMaterialService prdMaterialService;

    @GetMapping
    public Result<PageResult<PrdMaterial>> list(@RequestParam(defaultValue = "1") int pageNum,
                                                  @RequestParam(defaultValue = "10") int pageSize,
                                                  @RequestParam(required = false) String category,
                                                  @RequestParam(required = false) String keyword) {
        log.info("分页查询物料: pageNum={}, pageSize={}, category={}, keyword={}", pageNum, pageSize, category, keyword);
        return Result.success(prdMaterialService.page(pageNum, pageSize, category, keyword));
    }

    @PostMapping
    public Result<Void> add(@RequestBody PrdMaterial material) {
        prdMaterialService.add(material);
        return Result.success();
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody PrdMaterial material) {
        material.setId(id);
        prdMaterialService.update(material);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        prdMaterialService.delete(id);
        return Result.success();
    }

    @PutMapping("/{id}/stock")
    public Result<Void> updateStock(@PathVariable Long id, @RequestBody Map<String, Object> data) {
        BigDecimal quantity = new BigDecimal(data.get("quantity").toString());
        prdMaterialService.updateStock(id, quantity);
        return Result.success();
    }
}
