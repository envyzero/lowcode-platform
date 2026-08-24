package com.lowcode.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lowcode.system.entity.SysOperLog;
import com.lowcode.system.mapper.SysOperLogMapper;
import com.lowcode.system.service.SysOperLogService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class SysOperLogServiceImpl extends ServiceImpl<SysOperLogMapper, SysOperLog> implements SysOperLogService {

    @Override
    public IPage<SysOperLog> pageQuery(Page<SysOperLog> page, String module, String username, Integer status) {
        LambdaQueryWrapper<SysOperLog> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(module)) {
            wrapper.like(SysOperLog::getModule, module);
        }
        if (StringUtils.hasText(username)) {
            wrapper.like(SysOperLog::getUsername, username);
        }
        if (status != null) {
            wrapper.eq(SysOperLog::getStatus, status);
        }
        wrapper.orderByDesc(SysOperLog::getCreateTime);
        return this.page(page, wrapper);
    }

    @Override
    public void cleanLog() {
        this.remove(new LambdaQueryWrapper<SysOperLog>()
                .lt(SysOperLog::getCreateTime, java.time.LocalDateTime.now().minusDays(30)));
    }
}