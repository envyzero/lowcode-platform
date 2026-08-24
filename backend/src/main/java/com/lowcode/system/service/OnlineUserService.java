package com.lowcode.system.service;

import com.lowcode.system.entity.SysUser;

import java.util.List;
import java.util.Map;

public interface OnlineUserService {

    /** 登录成功后记录在线会话（Redis，TTL=token 有效期） */
    void recordLogin(SysUser user, List<String> roles);

    /** 退出登录清除在线会话 */
    void removeLogin(Long userId);

    /** 查询所有在线用户 */
    List<Map<String, Object>> listOnline();

    /** 强制下线 */
    void forceLogout(Long userId);
}