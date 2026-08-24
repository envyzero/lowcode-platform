package com.lowcode.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lowcode.system.entity.SysMenu;
import com.lowcode.system.mapper.SysMenuMapper;
import com.lowcode.system.mapper.SysUserMapper;
import com.lowcode.system.service.SysMenuService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class SysMenuServiceImpl extends ServiceImpl<SysMenuMapper, SysMenu> implements SysMenuService {

    @Autowired
    private SysUserMapper sysUserMapper;

    @Override
    public List<SysMenu> buildMenuTree(List<SysMenu> menus) {
        List<SysMenu> tree = new ArrayList<>();
        Map<Long, List<SysMenu>> byParent = menus.stream()
                .collect(Collectors.groupingBy(SysMenu::getParentId));
        List<SysMenu> roots = byParent.getOrDefault(0L, new ArrayList<>());
        roots.sort(Comparator.comparing(SysMenu::getSort));
        for (SysMenu root : roots) {
            buildChildren(root, byParent);
            tree.add(root);
        }
        return tree;
    }

    private void buildChildren(SysMenu parent, Map<Long, List<SysMenu>> byParent) {
        List<SysMenu> children = byParent.getOrDefault(parent.getId(), new ArrayList<>());
        children.sort(Comparator.comparing(SysMenu::getSort));
        for (SysMenu child : children) {
            buildChildren(child, byParent);
        }
        if (!children.isEmpty()) {
            parent.setChildren(children);
        }
    }

    @Override
    public List<SysMenu> listByUserId(Long userId) {
        // admin 角色（role_key=admin）拥有全部菜单；其余按角色-菜单关联查
        List<String> roleKeys = sysUserMapper.selectRoleKeysByUserId(userId);
        if (roleKeys.contains("admin")) {
            return this.list(new LambdaQueryWrapper<SysMenu>()
                    .eq(SysMenu::getStatus, 1)
                    .orderByAsc(SysMenu::getSort));
        }
        return this.list(new LambdaQueryWrapper<SysMenu>()
                .inSql(SysMenu::getId,
                        "SELECT DISTINCT rm.menu_id FROM sys_role_menu rm " +
                        "INNER JOIN sys_user_role ur ON ur.role_id = rm.role_id " +
                        "WHERE ur.user_id = " + userId)
                .eq(SysMenu::getStatus, 1)
                .orderByAsc(SysMenu::getSort));
    }

    @Override
    public List<String> listPermsByUserId(Long userId) {
        List<String> perms = sysUserMapper.selectPermsByUserId(userId);
        List<String> roleKeys = sysUserMapper.selectRoleKeysByUserId(userId);
        if (roleKeys.contains("admin")) {
            // admin 角色返回通配符，前端/接口放行所有
            return List.of("*:*:*");
        }
        return perms;
    }
}