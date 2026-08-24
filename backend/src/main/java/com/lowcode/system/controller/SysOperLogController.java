package com.lowcode.system.controller;

import com.lowcode.common.vo.PageVo;
import com.lowcode.common.vo.ResultVo;
import com.lowcode.system.entity.SysOperLog;
import com.lowcode.system.service.SysOperLogService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * 操作日志接口。权限码：monitor:operlog:list / remove。
 */
@RestController
@RequestMapping("/monitor/operlog")
public class SysOperLogController {

    @Autowired
    private SysOperLogService sysOperLogService;

    @GetMapping("/list")
    @PreAuthorize("@ss.hasPermi('monitor:operlog:list')")
    public ResultVo<PageVo<SysOperLog>> list(@RequestParam(defaultValue = "1") long page,
                                             @RequestParam(defaultValue = "10") long size,
                                             @RequestParam(required = false) String module,
                                             @RequestParam(required = false) String username,
                                             @RequestParam(required = false) Integer status) {
        IPage<SysOperLog> result = sysOperLogService.pageQuery(new Page<>(page, size), module, username, status);
        return ResultVo.ok(PageVo.of(result));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("@ss.hasPermi('monitor:operlog:remove')")
    public ResultVo<Void> delete(@PathVariable Long id) {
        sysOperLogService.removeById(id);
        return ResultVo.ok();
    }

    @DeleteMapping("/clean")
    @PreAuthorize("@ss.hasPermi('monitor:operlog:remove')")
    public ResultVo<Void> clean() {
        sysOperLogService.cleanLog();
        return ResultVo.ok();
    }
}