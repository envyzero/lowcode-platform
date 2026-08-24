package com.lowcode.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.lowcode.system.entity.SysDept;

import java.util.List;

public interface SysDeptService extends IService<SysDept> {

    /** 构建部门树 */
    List<SysDept> buildDeptTree(List<SysDept> depts);

    /** 校验部门名称在兄弟节点中唯一 */
    void checkDeptNameUnique(SysDept dept);

    /** 删除部门（校验是否有子部门/关联用户） */
    void deleteDept(Long deptId);
}