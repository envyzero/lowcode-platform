package com.lowcode.system.controller;

import com.lowcode.common.annotation.OperLog;
import com.lowcode.common.vo.PageVo;
import com.lowcode.common.vo.ResultVo;
import com.lowcode.system.entity.SysRole;
import com.lowcode.system.service.SysRoleService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 角色管理接口。权限码：system:role:list / add / edit / remove。
 */
@RestController
@RequestMapping("/system/role")
public class SysRoleController {

    @Autowired
    private SysRoleService sysRoleService;

    @GetMapping("/list")
    @PreAuthorize("@ss.hasPermi('system:role:list')")
    public ResultVo<PageVo<SysRole>> list(@RequestParam(defaultValue = "1") long page,
                                          @RequestParam(defaultValue = "10") long size,
                                          @RequestParam(required = false) String roleName,
                                          @RequestParam(required = false) Integer status) {
        IPage<SysRole> result = sysRoleService.pageQuery(new Page<>(page, size), roleName, status);
        return ResultVo.ok(PageVo.of(result));
    }

    /** 全部角色（下拉框用） */
    @GetMapping("/all")
    public ResultVo<List<SysRole>> all() {
        return ResultVo.ok(sysRoleService.list());
    }

    @GetMapping("/{id}")
    @PreAuthorize("@ss.hasPermi('system:role:list')")
    public ResultVo<Object> detail(@PathVariable @NotNull Long id) {
        return ResultVo.ok(Map.of("role", sysRoleService.getById(id),
                "menuIds", sysRoleService.getMenuIds(id)));
    }

    @PostMapping
    @OperLog(module = "角色管理", operation = "新增")
    @PreAuthorize("@ss.hasPermi('system:role:add')")
    public ResultVo<Void> create(@RequestBody RoleSaveDTO dto) {
        sysRoleService.createRole(dto.toRole(), dto.getMenuIds());
        return ResultVo.ok();
    }

    @PutMapping
    @OperLog(module = "角色管理", operation = "修改")
    @PreAuthorize("@ss.hasPermi('system:role:edit')")
    public ResultVo<Void> update(@RequestBody RoleSaveDTO dto) {
        sysRoleService.updateRole(dto.toRole(), dto.getMenuIds());
        return ResultVo.ok();
    }

    @DeleteMapping("/{id}")
    @OperLog(module = "角色管理", operation = "删除")
    @PreAuthorize("@ss.hasPermi('system:role:remove')")
    public ResultVo<Void> delete(@PathVariable @NotNull Long id) {
        sysRoleService.removeById(id);
        return ResultVo.ok();
    }

    public static class RoleSaveDTO {
        private Long id;
        @NotBlank
        private String roleName;
        @NotBlank
        private String roleKey;
        private Integer sort;
        private Integer status;
        private String remark;
        private List<Long> menuIds;

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getRoleName() { return roleName; }
        public void setRoleName(String roleName) { this.roleName = roleName; }
        public String getRoleKey() { return roleKey; }
        public void setRoleKey(String roleKey) { this.roleKey = roleKey; }
        public Integer getSort() { return sort; }
        public void setSort(Integer sort) { this.sort = sort; }
        public Integer getStatus() { return status; }
        public void setStatus(Integer status) { this.status = status; }
        public String getRemark() { return remark; }
        public void setRemark(String remark) { this.remark = remark; }
        public List<Long> getMenuIds() { return menuIds; }
        public void setMenuIds(List<Long> menuIds) { this.menuIds = menuIds; }

        public SysRole toRole() {
            SysRole role = new SysRole();
            role.setId(id);
            role.setRoleName(roleName);
            role.setRoleKey(roleKey);
            role.setSort(sort == null ? 0 : sort);
            role.setStatus(status == null ? 1 : status);
            role.setRemark(remark);
            return role;
        }
    }
}