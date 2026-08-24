package com.lowcode.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lowcode.common.exception.BizException;
import com.lowcode.system.entity.SysDept;
import com.lowcode.system.entity.SysUser;
import com.lowcode.system.mapper.SysDeptMapper;
import com.lowcode.system.mapper.SysUserMapper;
import com.lowcode.system.service.SysDeptService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class SysDeptServiceImpl extends ServiceImpl<SysDeptMapper, SysDept> implements SysDeptService {

    @Autowired
    private SysUserMapper sysUserMapper;

    @Override
    public List<SysDept> buildDeptTree(List<SysDept> depts) {
        List<SysDept> tree = new ArrayList<>();
        Map<Long, List<SysDept>> byParent = depts.stream()
                .collect(Collectors.groupingBy(SysDept::getParentId));
        List<SysDept> roots = byParent.getOrDefault(0L, new ArrayList<>());
        roots.sort(Comparator.comparing(SysDept::getSort));
        for (SysDept root : roots) {
            buildChildren(root, byParent);
            tree.add(root);
        }
        return tree;
    }

    private void buildChildren(SysDept parent, Map<Long, List<SysDept>> byParent) {
        List<SysDept> children = byParent.getOrDefault(parent.getId(), new ArrayList<>());
        children.sort(Comparator.comparing(SysDept::getSort));
        for (SysDept child : children) {
            buildChildren(child, byParent);
        }
        if (!children.isEmpty()) {
            parent.setChildren(children);
        }
    }

    @Override
    public void checkDeptNameUnique(SysDept dept) {
        if (!StringUtils.hasText(dept.getDeptName())) {
            return;
        }
        Long count = this.count(new LambdaQueryWrapper<SysDept>()
                .eq(SysDept::getParentId, dept.getParentId() == null ? 0L : dept.getParentId())
                .eq(SysDept::getDeptName, dept.getDeptName())
                .ne(dept.getId() != null, SysDept::getId, dept.getId()));
        if (count > 0) {
            throw new BizException("同一层级下部门名称已存在");
        }
    }

    @Override
    public void deleteDept(Long deptId) {
        long childCount = this.count(new LambdaQueryWrapper<SysDept>().eq(SysDept::getParentId, deptId));
        if (childCount > 0) {
            throw new BizException("存在下级部门，不允许删除");
        }
        Long userCount = sysUserMapper.selectCount(new LambdaQueryWrapper<SysUser>().eq(SysUser::getDeptId, deptId));
        if (userCount > 0) {
            throw new BizException("部门下存在用户，不允许删除");
        }
        this.removeById(deptId);
    }
}