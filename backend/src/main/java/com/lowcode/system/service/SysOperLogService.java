package com.lowcode.system.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.lowcode.system.entity.SysOperLog;

public interface SysOperLogService extends IService<SysOperLog> {

    IPage<SysOperLog> pageQuery(Page<SysOperLog> page, String module, String username, Integer status);

    /** 清空日志（保留最近 30 天） */
    void cleanLog();
}