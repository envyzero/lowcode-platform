package com.lowcode.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.lowcode.system.entity.SysMenu;

import java.util.List;

public interface SysMenuService extends IService<SysMenu> {

    /** 菜单树（目录→菜单→按钮） */
    List<SysMenu> buildMenuTree(List<SysMenu> menus);

    /** 当前用户可见的菜单（含按钮权限码） */
    List<SysMenu> listByUserId(Long userId);

    /** 当前用户的权限码集合 */
    List<String> listPermsByUserId(Long userId);
}