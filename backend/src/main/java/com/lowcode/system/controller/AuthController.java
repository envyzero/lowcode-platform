package com.lowcode.system.controller;

import com.lowcode.common.vo.ResultVo;
import com.lowcode.system.dto.LoginDTO;
import com.lowcode.system.dto.RegisterDTO;
import com.lowcode.system.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 认证接口：登录/注册/刷新（放行路径，见 SecurityConfig）。
 */
@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    @PostMapping("/login")
    public ResultVo<Object> login(@Valid @RequestBody LoginDTO dto) {
        return authService.login(dto);
    }

    @PostMapping("/register")
    public ResultVo<Object> register(@Valid @RequestBody RegisterDTO dto) {
        return authService.register(dto);
    }

    @PostMapping("/refresh")
    public ResultVo<Object> refresh(@RequestBody(required = false) Map<String, String> body) {
        return authService.refresh(body == null ? null : body.get("refreshToken"));
    }
}