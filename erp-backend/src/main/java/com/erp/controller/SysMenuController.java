package com.erp.controller;

import com.erp.common.Result;
import com.erp.entity.SysMenu;
import com.erp.service.SysMenuService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import java.util.List;

@RestController
@RequestMapping("/api/sys/menu")
public class SysMenuController {

    private static final Logger log = LoggerFactory.getLogger(SysMenuController.class);

    @Resource
    private SysMenuService sysMenuService;

    @GetMapping("/tree")
    public Result<List<SysMenu>> tree() {
        log.info("查询菜单树");
        return Result.success(sysMenuService.tree());
    }

    @GetMapping
    public Result<List<SysMenu>> list() {
        log.info("查询菜单列表");
        return Result.success(sysMenuService.tree());
    }

    @PostMapping
    public Result<Void> add(@RequestBody SysMenu menu) {
        sysMenuService.add(menu);
        return Result.success();
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody SysMenu menu) {
        menu.setId(id);
        sysMenuService.update(menu);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        sysMenuService.delete(id);
        return Result.success();
    }
}
