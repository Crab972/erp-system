package com.erp.controller;

import com.erp.common.PageResult;
import com.erp.common.Result;
import com.erp.entity.SysLog;
import com.erp.service.SysLogService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;

@RestController
@RequestMapping("/api/sys/log")
public class SysLogController {

    private static final Logger log = LoggerFactory.getLogger(SysLogController.class);

    @Resource
    private SysLogService sysLogService;

    @GetMapping
    public Result<PageResult<SysLog>> list(@RequestParam(defaultValue = "1") int pageNum,
                                            @RequestParam(defaultValue = "10") int pageSize,
                                            @RequestParam(required = false) String keyword) {
        log.info("分页查询日志: pageNum={}, pageSize={}, keyword={}", pageNum, pageSize, keyword);
        return Result.success(sysLogService.page(pageNum, pageSize, keyword));
    }

    @DeleteMapping
    public Result<Void> clear() {
        sysLogService.clear();
        return Result.success();
    }
}
