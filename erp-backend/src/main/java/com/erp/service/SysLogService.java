package com.erp.service;

import com.erp.common.PageResult;
import com.erp.entity.SysLog;

public interface SysLogService {
    PageResult<SysLog> page(int pageNum, int pageSize, String keyword);
    void clear();
}
