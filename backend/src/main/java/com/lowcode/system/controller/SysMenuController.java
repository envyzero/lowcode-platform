package com.lowcode.system.controller;

import com.lowcode.common.vo.ResultVo;
import com.lowcode.security.SecurityUtils;
import com.lowcode.system.entity.SysMenu;
import com.lowcode.system.service.SysMenuService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * 菜单接口：菜单树 + 当前用户权限码（前端动态路由/按钮控制驱动）。
 */
@RestController
@RequestMapping("/system/menu")
public class SysMenuController {

    @Autowired
    private SysMenuService sysMenuService;

    @GetMapping("/tree")
    public ResultVo<List<SysMenu>> tree() {
        List<SysMenu> all = sysMenuService.list();
        return ResultVo.ok(sysMenuService.buildMenuTree(all));
    }

    /** 当前登录用户可见的菜单（前端侧边栏） */
    @GetMapping("/user")
    public ResultVo<List<SysMenu>> userMenus() {
        return ResultVo.ok(sysMenuService.listByUserId(SecurityUtils.getUserId()));
    }

    /** 当前登录用户的权限码集合 */
    @GetMapping("/perms")
    public ResultVo<Map<String, List<String>>> perms() {
        return ResultVo.ok(Map.of("perms", sysMenuService.listPermsByUserId(SecurityUtils.getUserId())));
    }
}