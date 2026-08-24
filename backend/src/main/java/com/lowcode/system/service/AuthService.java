package com.lowcode.system.service;

import com.lowcode.common.vo.ResultVo;
import com.lowcode.system.dto.LoginDTO;
import com.lowcode.system.dto.RegisterDTO;

/**
 * 认证服务：登录签发双 Token、注册、刷新。
 */
public interface AuthService {

    /** 登录：校验用户名密码，签发 access+refresh，附带用户信息与权限码 */
    ResultVo<Object> login(LoginDTO dto);

    /** 注册：默认绑定 common 角色 */
    ResultVo<Object> register(RegisterDTO dto);

    /** 刷新：用 refresh token 换新 access token */
    ResultVo<Object> refresh(String refreshToken);
}