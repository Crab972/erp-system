package com.erp.controller;

import com.erp.common.PageResult;
import com.erp.common.Result;
import com.erp.entity.CrmCustomer;
import com.erp.service.CrmCustomerService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;

@RestController
@RequestMapping("/api/crm/customer")
public class CrmCustomerController {

    private static final Logger log = LoggerFactory.getLogger(CrmCustomerController.class);

    @Resource
    private CrmCustomerService crmCustomerService;

    @GetMapping
    public Result<PageResult<CrmCustomer>> list(@RequestParam(defaultValue = "1") int pageNum,
                                                  @RequestParam(defaultValue = "10") int pageSize,
                                                  @RequestParam(required = false) String keyword) {
        log.info("分页查询客户: pageNum={}, pageSize={}, keyword={}", pageNum, pageSize, keyword);
        return Result.success(crmCustomerService.page(pageNum, pageSize, keyword));
    }

    @PostMapping
    public Result<Void> add(@RequestBody CrmCustomer customer) {
        crmCustomerService.add(customer);
        return Result.success();
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody CrmCustomer customer) {
        customer.setId(id);
        crmCustomerService.update(customer);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        crmCustomerService.delete(id);
        return Result.success();
    }
}
