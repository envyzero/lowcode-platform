package com.lowcode.system.controller;

import com.lowcode.common.vo.ResultVo;
import com.lowcode.security.SecurityUtils;
import com.lowcode.system.entity.SysUser;
import com.lowcode.system.mapper.SysUserMapper;
import com.lowcode.system.service.SysUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 当前登录用户信息。
 */
@RestController
@RequestMapping("/system/profile")
public class ProfileController {

    @Autowired
    private SysUserService sysUserService;

    @Autowired
    private SysUserMapper sysUserMapper;

    @GetMapping("/me")
    public ResultVo<Object> me() {
        Long userId = SecurityUtils.getUserId();
        SysUser user = sysUserService.getById(userId);
        List<String> roleKeys = sysUserMapper.selectRoleKeysByUserId(userId);
        Map<String, Object> data = new HashMap<>();
        data.put("userId", user.getId());
        data.put("username", user.getUsername());
        data.put("nickname", user.getNickname());
        data.put("email", user.getEmail());
        data.put("phone", user.getPhone());
        data.put("roles", roleKeys);
        return ResultVo.ok(data);
    }
}