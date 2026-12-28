package com.erp.service;

import com.erp.common.PageResult;
import com.erp.entity.SysUser;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

public interface SysUserService {
    String login(String username, String password);
    PageResult<SysUser> page(int pageNum, int pageSize, String keyword);
    void add(SysUser user);
    void update(SysUser user);
    void delete(Long id);
    void resetPassword(Long id);
    void updateStatus(Long id, Integer status);
}
