package com.erp.service;

import com.erp.common.PageResult;
import com.erp.entity.SysRole;

public interface SysRoleService {
    PageResult<SysRole> page(int pageNum, int pageSize, String keyword);
    void add(SysRole role);
    void update(SysRole role);
    void delete(Long id);
    void assignMenus(Long roleId, java.util.List<Long> menuIds);
}
