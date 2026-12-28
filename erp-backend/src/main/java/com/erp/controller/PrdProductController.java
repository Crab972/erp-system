package com.erp.controller;

import com.erp.common.PageResult;
import com.erp.common.Result;
import com.erp.entity.PrdProduct;
import com.erp.service.PrdProductService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;

@RestController
@RequestMapping("/api/prd/product")
public class PrdProductController {

    private static final Logger log = LoggerFactory.getLogger(PrdProductController.class);

    @Resource
    private PrdProductService prdProductService;

    @GetMapping
    public Result<PageResult<PrdProduct>> list(@RequestParam(defaultValue = "1") int pageNum,
                                                @RequestParam(defaultValue = "10") int pageSize,
                                                @RequestParam(required = false) Long categoryId,
                                                @RequestParam(required = false) String keyword) {
        log.info("分页查询产品: pageNum={}, pageSize={}, categoryId={}, keyword={}", pageNum, pageSize, categoryId, keyword);
        return Result.success(prdProductService.page(pageNum, pageSize, categoryId, keyword));
    }

    @PostMapping
    public Result<Void> add(@RequestBody PrdProduct product) {
        prdProductService.add(product);
        return Result.success();
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody PrdProduct product) {
        product.setId(id);
        prdProductService.update(product);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        prdProductService.delete(id);
        return Result.success();
    }
}
