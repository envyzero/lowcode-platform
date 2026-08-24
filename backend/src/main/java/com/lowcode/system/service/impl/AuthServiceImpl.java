package com.lowcode.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.lowcode.common.exception.BizException;
import com.lowcode.common.vo.ResultVo;
import com.lowcode.security.JwtUtil;
import com.lowcode.system.dto.LoginDTO;
import com.lowcode.system.dto.RegisterDTO;
import com.lowcode.system.entity.SysRole;
import com.lowcode.system.entity.SysUser;
import com.lowcode.system.mapper.SysUserMapper;
import com.lowcode.system.service.AuthService;
import com.lowcode.system.service.OnlineUserService;
import com.lowcode.system.service.SysMenuService;
import com.lowcode.system.service.SysRoleService;
import com.lowcode.system.service.SysUserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class AuthServiceImpl implements AuthService {

    @Autowired
    private SysUserService sysUserService;

    @Autowired
    private SysMenuService sysMenuService;

    @Autowired
    private SysRoleService sysRoleService;

    @Autowired
    private SysUserMapper sysUserMapper;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private OnlineUserService onlineUserService;

    @Override
    public ResultVo<Object> login(LoginDTO dto) {
        SysUser user = sysUserService.getByUsername(dto.getUsername());
        if (user == null || !passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            throw new BizException("用户名或密码错误");
        }
        if (user.getStatus() == null || user.getStatus() != 1) {
            throw new BizException("账号已被停用");
        }

        // 加载角色与权限码 → 放进 JWT
        List<String> roleKeys = sysUserMapper.selectRoleKeysByUserId(user.getId());
        List<String> perms = sysMenuService.listPermsByUserId(user.getId());

        String accessToken = jwtUtil.generateAccessToken(user.getId(), user.getUsername(), roleKeys, perms);
        String refreshToken = jwtUtil.generateRefreshToken(user.getId(), user.getUsername());

        Map<String, Object> data = new HashMap<>();
        data.put("accessToken", accessToken);
        data.put("refreshToken", refreshToken);
        data.put("userId", user.getId());
        data.put("username", user.getUsername());
        data.put("nickname", user.getNickname());
        data.put("roles", roleKeys);
        data.put("perms", perms);

        // 记录在线会话（Redis）
        onlineUserService.recordLogin(user, roleKeys);
        return ResultVo.ok(data);
    }

    @Override
    public ResultVo<Object> register(RegisterDTO dto) {
        if (sysUserService.getByUsername(dto.getUsername()) != null) {
            throw new BizException("用户名已存在");
        }
        SysUser user = new SysUser();
        user.setUsername(dto.getUsername());
        // 原文密码交给 createUser 统一 BCrypt 加密，避免二次加密
        user.setPassword(dto.getPassword());
        user.setNickname(dto.getNickname() == null ? dto.getUsername() : dto.getNickname());
        user.setPhone(dto.getPhone());
        user.setStatus(1);

        // 默认绑定 common 角色
        List<Long> commonRoleIds = getCommonRoleIds();
        sysUserService.createUser(user, commonRoleIds);
        return ResultVo.ok();
    }

    @Override
    public ResultVo<Object> refresh(String refreshToken) {
        if (refreshToken == null || refreshToken.isBlank()) {
            throw new BizException("refreshToken 不能为空");
        }
        try {
            Long userId = jwtUtil.getUserId(refreshToken);
            String username = jwtUtil.getUsername(refreshToken);
            SysUser user = sysUserService.getById(userId);
            if (user == null || user.getStatus() == null || user.getStatus() != 1) {
                throw new BizException("账号不存在或已停用");
            }
            List<String> roleKeys = sysUserMapper.selectRoleKeysByUserId(userId);
            List<String> perms = sysMenuService.listPermsByUserId(userId);
            String accessToken = jwtUtil.generateAccessToken(userId, username, roleKeys, perms);
            Map<String, Object> data = new HashMap<>();
            data.put("accessToken", accessToken);
            return ResultVo.ok(data);
        } catch (BizException e) {
            throw e;
        } catch (Exception e) {
            throw new BizException(401, "refreshToken 无效或已过期");
        }
    }

    private List<Long> getCommonRoleIds() {
        SysRole common = sysRoleService.getOne(new LambdaQueryWrapper<SysRole>()
                .eq(SysRole::getRoleKey, "common"));
        return common == null ? List.of() : List.of(common.getId());
    }
}