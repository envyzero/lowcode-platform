package com.lowcode.system.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.lowcode.system.entity.SysRole;

import java.util.List;

public interface SysRoleService extends IService<SysRole> {

    IPage<SysRole> pageQuery(Page<SysRole> page, String roleName, Integer status);

    /** 新增角色并绑定菜单 */
    void createRole(SysRole role, List<Long> menuIds);

    /** 修改角色并重绑菜单 */
    void updateRole(SysRole role, List<Long> menuIds);

    /** 查询角色已绑定菜单 id */
    List<Long> getMenuIds(Long roleId);

    /** 校验角色标识唯一 */
    void checkRoleKeyUnique(String roleKey, Long excludeId);
}