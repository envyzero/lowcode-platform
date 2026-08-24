package com.lowcode.common.aspect;

import com.lowcode.common.annotation.DataScope;
import com.lowcode.security.SecurityUtils;
import com.lowcode.system.entity.SysRole;
import com.lowcode.system.entity.SysUser;
import com.lowcode.system.mapper.SysDeptMapper;
import com.lowcode.system.mapper.SysUserMapper;
import com.lowcode.system.mapper.SysRoleMapper;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;

/**
 * 数据权限切面：在 @DataScope 标注的 Mapper 方法执行前，
 * 根据当前登录用户的角色 data_scope 计算可访问范围，把 SQL 片段写入方法参数中的 Map。
 *
 * 五种范围：
 *   1 全部数据 → 不加条件
 *   2 本部门   → d.dept_id = 用户部门
 *   3 本部门及以下 → d.dept_id IN (部门树递归)
 *   4 仅本人   → u.user_id = 当前用户
 *   5 自定义   → d.dept_id IN (角色配置的部门)
 *
 * 面试点：为什么在 Mapper 层拼接？—— 数据权限本质是行级过滤，
 * 与查询语句耦合，放 SQL 层最直接；用 ${} 占位由切面注入，业务零侵入。
 */
@Slf4j
@Aspect
@Component
public class DataScopeAspect {

    @Autowired
    private SysUserMapper sysUserMapper;

    @Autowired
    private SysRoleMapper sysRoleMapper;

    @Autowired
    private SysDeptMapper sysDeptMapper;

    @Before("@annotation(dataScope)")
    public void doBefore(JoinPoint joinPoint, DataScope dataScope) {
        try {
            Long userId = SecurityUtils.getUserId();
            String sql = buildDataScopeSql(userId, dataScope);
            if (sql == null || sql.isBlank()) {
                return;
            }
            // 从方法参数中找到 Map，注入 dataScope 片段
            Object[] args = joinPoint.getArgs();
            Method method = ((MethodSignature) joinPoint.getSignature()).getMethod();
            String[] paramNames = new String[0];
            try {
                paramNames = ((MethodSignature) joinPoint.getSignature()).getParameterNames();
            } catch (Exception ignored) {
            }
            java.lang.reflect.Parameter[] parameters = method.getParameters();
            for (int i = 0; i < args.length; i++) {
                if (args[i] instanceof Map<?, ?> map) {
                    // 按参数名 dataScope 注入
                    String name = i < parameters.length ? parameters[i].getName() : "";
                    if ("params".equals(name) || "dataScope".equals(name)) {
                        ((Map<String, Object>) map).put("dataScope", sql);
                        return;
                    }
                }
            }
        } catch (Exception e) {
            // 数据权限计算失败不阻断业务（降级为不加条件），记录日志
            log.warn("数据权限注入失败", e);
        }
    }

    /** 计算当前用户的数据权限 SQL 片段 */
    private String buildDataScopeSql(Long userId, DataScope dataScope) {
        SysUser user = sysUserMapper.selectById(userId);
        if (user == null || user.getDeptId() == null) {
            return "";
        }
        List<SysRole> roles = sysRoleMapper.selectRolesByUserId(userId);
        // 多角色取最严格范围（data_scope 数值越大限制越严：4仅本人 > 5自定义 > 3本部门及以下 > 2本部门 > 1全部）
        int maxScope = roles.stream()
                .map(r -> r.getDataScope() == null ? 1 : r.getDataScope())
                .max(Integer::compareTo)
                .orElse(1);
        // 若任一角色是"全部"（1），实际是 admin 这类超管，直接放行全部
        boolean anyAll = roles.stream().anyMatch(r -> r.getDataScope() != null && r.getDataScope() == 1);
        if (anyAll) {
            return "";
        }
        String deptAlias = dataScope.deptAlias();
        String userAlias = dataScope.userAlias();
        switch (maxScope) {
            case 2 -> {
                if (deptAlias.isBlank()) return "";
                return " AND " + deptAlias + ".dept_id = " + user.getDeptId();
            }
            case 3 -> {
                if (deptAlias.isBlank()) return "";
                List<Long> deptIds = sysDeptMapper.selectDeptAndChildren(user.getDeptId());
                if (deptIds.isEmpty()) return "";
                return " AND " + deptAlias + ".dept_id IN (" + joinIds(deptIds) + ")";
            }
            case 4 -> {
                if (userAlias.isBlank()) return "";
                return " AND " + userAlias + ".user_id = " + userId;
            }
            case 5 -> {
                if (deptAlias.isBlank()) return "";
                List<Long> deptIds = sysRoleMapper.selectDeptIdsByRoles(roles.stream().map(SysRole::getId).toList());
                if (deptIds.isEmpty()) return "";
                return " AND " + deptAlias + ".dept_id IN (" + joinIds(deptIds) + ")";
            }
            default -> {
                return "";
            }
        }
    }

    private String joinIds(List<Long> ids) {
        return ids.stream().map(String::valueOf).reduce((a, b) -> a + "," + b).orElse("");
    }
}