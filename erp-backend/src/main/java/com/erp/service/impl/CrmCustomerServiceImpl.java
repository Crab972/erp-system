package com.erp.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.erp.common.PageResult;
import com.erp.entity.CrmCustomer;
import com.erp.mapper.CrmCustomerMapper;
import com.erp.service.CrmCustomerService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;
import java.time.LocalDateTime;

@Service
public class CrmCustomerServiceImpl implements CrmCustomerService {

    private static final Logger log = LoggerFactory.getLogger(CrmCustomerServiceImpl.class);

    @Resource
    private CrmCustomerMapper crmCustomerMapper;

    @Override
    public PageResult<CrmCustomer> page(int pageNum, int pageSize, String keyword) {
        LambdaQueryWrapper<CrmCustomer> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like(CrmCustomer::getCustomerName, keyword)
                    .or().like(CrmCustomer::getContactPerson, keyword)
                    .or().like(CrmCustomer::getPhone, keyword));
        }
        wrapper.orderByDesc(CrmCustomer::getCreateTime);
        Page<CrmCustomer> page = crmCustomerMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
        return PageResult.of(page.getTotal(), page.getRecords());
    }

    @Override
    @Transactional
    public void add(CrmCustomer customer) {
        customer.setCreateTime(LocalDateTime.now());
        customer.setUpdateTime(LocalDateTime.now());
        customer.setStatus(1);
        crmCustomerMapper.insert(customer);
    }

    @Override
    @Transactional
    public void update(CrmCustomer customer) {
        customer.setUpdateTime(LocalDateTime.now());
        crmCustomerMapper.updateById(customer);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        crmCustomerMapper.deleteById(id);
    }
}
