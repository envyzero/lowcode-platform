package com.lowcode.system.controller;

import com.lowcode.common.vo.ResultVo;
import com.lowcode.system.service.OnlineUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 在线用户接口。权限码：monitor:online:list / forceLogout。
 */
@RestController
@RequestMapping("/monitor/online")
public class OnlineUserController {

    @Autowired
    private OnlineUserService onlineUserService;

    @GetMapping("/list")
    @PreAuthorize("@ss.hasPermi('monitor:online:list')")
    public ResultVo<List<Map<String, Object>>> list() {
        return ResultVo.ok(onlineUserService.listOnline());
    }

    @DeleteMapping("/{userId}")
    @PreAuthorize("@ss.hasPermi('monitor:online:forceLogout')")
    public ResultVo<Void> forceLogout(@PathVariable Long userId) {
        onlineUserService.forceLogout(userId);
        return ResultVo.ok();
    }
}