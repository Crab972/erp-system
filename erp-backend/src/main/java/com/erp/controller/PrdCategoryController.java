package com.erp.controller;

import com.erp.common.Result;
import com.erp.entity.PrdCategory;
import com.erp.service.PrdCategoryService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/prd/category")
public class PrdCategoryController {

    private static final Logger log = LoggerFactory.getLogger(PrdCategoryController.class);

    @Resource
    private PrdCategoryService prdCategoryService;

    @GetMapping("/tree")
    public Result<List<PrdCategory>> tree() {
        log.info("查询产品分类树");
        return Result.success(prdCategoryService.tree());
    }

    @GetMapping
    public Result<List<PrdCategory>> list() {
        log.info("查询产品分类列表");
        return Result.success(prdCategoryService.tree());
    }

    @GetMapping("/page")
    public Result<Map<String, Object>> page(@RequestParam(defaultValue = "1") int pageNum,
                                             @RequestParam(defaultValue = "10") int pageSize) {
        log.info("分页查询产品分类：pageNum={}, pageSize={}", pageNum, pageSize);
        return Result.success(prdCategoryService.page(pageNum, pageSize));
    }

    @PostMapping
    public Result<Void> add(@RequestBody PrdCategory category) {
        prdCategoryService.add(category);
        return Result.success();
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody PrdCategory category) {
        category.setId(id);
        prdCategoryService.update(category);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        prdCategoryService.delete(id);
        return Result.success();
    }
}
