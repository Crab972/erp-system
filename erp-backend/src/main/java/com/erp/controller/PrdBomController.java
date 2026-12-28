package com.erp.controller;

import com.erp.common.PageResult;
import com.erp.common.Result;
import com.erp.entity.PrdBom;
import com.erp.entity.PrdBomItem;
import com.erp.service.PrdBomService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/prd/bom")
public class PrdBomController {

    private static final Logger log = LoggerFactory.getLogger(PrdBomController.class);

    @Resource
    private PrdBomService prdBomService;

    @GetMapping
    public Result<PageResult<PrdBom>> list(@RequestParam(defaultValue = "1") int pageNum,
                                            @RequestParam(defaultValue = "10") int pageSize,
                                            @RequestParam(required = false) Long productId,
                                            @RequestParam(required = false) String keyword) {
        log.info("分页查询BOM: pageNum={}, pageSize={}, productId={}, keyword={}", pageNum, pageSize, productId, keyword);
        return Result.success(prdBomService.page(pageNum, pageSize, productId, keyword));
    }

    @PostMapping
    public Result<Void> add(@RequestBody Map<String, Object> data) {
        PrdBom bom = new PrdBom();
        bom.setProductId(Long.valueOf(data.get("productId").toString()));
        bom.setBomCode((String) data.get("bomCode"));
        bom.setVersion((String) data.get("version"));
        bom.setDescription((String) data.get("description"));
        bom.setStatus((Integer) data.get("status"));
        List<PrdBomItem> items = new java.util.ArrayList<>();
        if (data.get("items") instanceof List) {
            for (Object obj : (List<?>) data.get("items")) {
                Map<String, Object> itemMap = (Map<String, Object>) obj;
                PrdBomItem item = new PrdBomItem();
                item.setMaterialId(Long.valueOf(itemMap.get("materialId").toString()));
                item.setMaterialName((String) itemMap.get("materialName"));
                item.setQuantity(new java.math.BigDecimal(itemMap.get("quantity").toString()));
                item.setUnit((String) itemMap.get("unit"));
                item.setRemark((String) itemMap.get("remark"));
                items.add(item);
            }
        }
        prdBomService.addWithItems(bom, items);
        return Result.success();
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody PrdBom bom) {
        bom.setId(id);
        prdBomService.update(bom);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        prdBomService.delete(id);
        return Result.success();
    }

    @GetMapping("/{id}/items")
    public Result<List<PrdBomItem>> getItems(@PathVariable Long id) {
        return Result.success(prdBomService.getItems(id));
    }
}
