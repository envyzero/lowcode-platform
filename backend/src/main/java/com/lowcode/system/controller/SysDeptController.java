package com.lowcode.system.controller;

import com.lowcode.common.annotation.OperLog;
import com.lowcode.common.vo.ResultVo;
import com.lowcode.security.PermissionService;
import com.lowcode.system.entity.SysDept;
import com.lowcode.system.service.SysDeptService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 部门管理接口。权限码：system:dept:list / add / edit / remove。
 */
@RestController
@RequestMapping("/system/dept")
public class SysDeptController {

    @Autowired
    private SysDeptService sysDeptService;

    @GetMapping("/tree")
    @PreAuthorize("@ss.hasPermi('system:dept:list')")
    public ResultVo<List<SysDept>> tree() {
        return ResultVo.ok(sysDeptService.buildDeptTree(sysDeptService.list()));
    }

    @PostMapping
    @OperLog(module = "部门管理", operation = "新增")
    @PreAuthorize("@ss.hasPermi('system:dept:add')")
    public ResultVo<Void> create(@RequestBody SysDept dept) {
        dept.setId(null);
        sysDeptService.checkDeptNameUnique(dept);
        sysDeptService.save(dept);
        return ResultVo.ok();
    }

    @PutMapping
    @OperLog(module = "部门管理", operation = "修改")
    @PreAuthorize("@ss.hasPermi('system:dept:edit')")
    public ResultVo<Void> update(@RequestBody SysDept dept) {
        sysDeptService.checkDeptNameUnique(dept);
        sysDeptService.updateById(dept);
        return ResultVo.ok();
    }

    @DeleteMapping("/{id}")
    @OperLog(module = "部门管理", operation = "删除")
    @PreAuthorize("@ss.hasPermi('system:dept:remove')")
    public ResultVo<Void> delete(@PathVariable Long id) {
        sysDeptService.deleteDept(id);
        return ResultVo.ok();
    }
}