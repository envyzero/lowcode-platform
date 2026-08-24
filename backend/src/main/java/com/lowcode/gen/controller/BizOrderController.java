package com.lowcode.gen.controller;

import com.lowcode.common.vo.ResultVo;
import com.lowcode.gen.entity.BizOrder;
import com.lowcode.gen.service.BizOrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;

/**
 * 数据权限演示接口：同一查询方法，不同角色返回不同数据。
 * - admin（全部）：5 条
 * - dev1（common仅本人）：2 条
 * - dev2（dept_mgr本部门及以下）：3 条
 * - ops1（common仅本人）：2 条
 */
@RestController
@RequestMapping("/demo/order")
public class BizOrderController {

    @Autowired
    private BizOrderService bizOrderService;

    @GetMapping("/list")
    public ResultVo<List<BizOrder>> list() {
        return ResultVo.ok(bizOrderService.listByDataScope(new HashMap<>()));
    }
}