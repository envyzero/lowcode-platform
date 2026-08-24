package com.lowcode.system.controller;

import com.lowcode.common.annotation.OperLog;
import com.lowcode.common.vo.PageVo;
import com.lowcode.common.vo.ResultVo;
import com.lowcode.system.dto.UserQueryDTO;
import com.lowcode.system.entity.SysUser;
import com.lowcode.system.service.SysUserService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.validation.constraints.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 用户管理接口。权限码：system:user:list / add / edit / remove。
 */
@RestController
@RequestMapping("/system/user")
public class SysUserController {

    @Autowired
    private SysUserService sysUserService;

    @GetMapping("/list")
    @PreAuthorize("@ss.hasPermi('system:user:list')")
    public ResultVo<PageVo<SysUser>> list(@RequestParam(defaultValue = "1") long page,
                                          @RequestParam(defaultValue = "10") long size,
                                          UserQueryDTO query) {
        IPage<SysUser> result = sysUserService.pageQuery(new Page<>(page, size),
                query.getUsername(), query.getPhone(), query.getStatus());
        return ResultVo.ok(PageVo.of(result));
    }

    @GetMapping("/{id}")
    @PreAuthorize("@ss.hasPermi('system:user:list')")
    public ResultVo<Object> detail(@PathVariable @NotNull Long id) {
        SysUser user = sysUserService.getById(id);
        return ResultVo.ok(Map.of("user", user, "roleIds", sysUserService.getRoleIds(id)));
    }

    @PostMapping
    @OperLog(module = "用户管理", operation = "新增")
    @PreAuthorize("@ss.hasPermi('system:user:add')")
    public ResultVo<Void> create(@RequestBody UserSaveDTO dto) {
        sysUserService.createUser(dto.toUser(), dto.getRoleIds());
        return ResultVo.ok();
    }

    @PutMapping
    @OperLog(module = "用户管理", operation = "修改")
    @PreAuthorize("@ss.hasPermi('system:user:edit')")
    public ResultVo<Void> update(@RequestBody UserSaveDTO dto) {
        sysUserService.updateUser(dto.toUser(), dto.getRoleIds());
        return ResultVo.ok();
    }

    @DeleteMapping("/{id}")
    @OperLog(module = "用户管理", operation = "删除")
    @PreAuthorize("@ss.hasPermi('system:user:remove')")
    public ResultVo<Void> delete(@PathVariable @NotNull Long id) {
        sysUserService.removeById(id);
        return ResultVo.ok();
    }

    @PutMapping("/resetPwd/{id}")
    @PreAuthorize("@ss.hasPermi('system:user:edit')")
    public ResultVo<Void> resetPassword(@PathVariable @NotNull Long id) {
        sysUserService.resetPassword(id);
        return ResultVo.ok();
    }

    /** 用户保存请求体 */
    public static class UserSaveDTO {
        private Long id;
        private String username;
        private String password;
        private String nickname;
        private Long deptId;
        private String email;
        private String phone;
        private Integer status;
        private List<Long> roleIds;

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
        public String getNickname() { return nickname; }
        public void setNickname(String nickname) { this.nickname = nickname; }
        public Long getDeptId() { return deptId; }
        public void setDeptId(Long deptId) { this.deptId = deptId; }
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public String getPhone() { return phone; }
        public void setPhone(String phone) { this.phone = phone; }
        public Integer getStatus() { return status; }
        public void setStatus(Integer status) { this.status = status; }
        public List<Long> getRoleIds() { return roleIds; }
        public void setRoleIds(List<Long> roleIds) { this.roleIds = roleIds; }

        public SysUser toUser() {
            SysUser user = new SysUser();
            user.setId(id);
            user.setUsername(username);
            user.setPassword(password);
            user.setNickname(nickname);
            user.setDeptId(deptId);
            user.setEmail(email);
            user.setPhone(phone);
            user.setStatus(status);
            return user;
        }
    }
}