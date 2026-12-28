package com.erp.service;

import com.erp.entity.SysMenu;
import java.util.List;

public interface SysMenuService {
    List<SysMenu> tree();
    void add(SysMenu menu);
    void update(SysMenu menu);
    void delete(Long id);
}
