package com.lowcode.system.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.lowcode.system.entity.SysUser;

import java.util.List;

public interface SysUserService extends IService<SysUser> {

    /** 分页查询用户（用户名/手机号/状态过滤） */
    IPage<SysUser> pageQuery(Page<SysUser> page, String username, String phone, Integer status);

    /** 新增用户并绑定角色 */
    void createUser(SysUser user, List<Long> roleIds);

    /** 修改用户并重绑角色 */
    void updateUser(SysUser user, List<Long> roleIds);

    /** 重置密码为 BCrypt(123456) */
    void resetPassword(Long userId);

    /** 修改本人密码 */
    void changePassword(Long userId, String oldPassword, String newPassword);

    /** 查询用户角色 id 列表 */
    List<Long> getRoleIds(Long userId);

    /** 按用户名查用户 */
    SysUser getByUsername(String username);
}