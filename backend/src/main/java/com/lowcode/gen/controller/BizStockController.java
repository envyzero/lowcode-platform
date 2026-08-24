package com.lowcode.gen.controller;

import com.lowcode.common.context.TenantContext;
import com.lowcode.common.vo.ResultVo;
import com.lowcode.gen.entity.BizStock;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.lowcode.gen.mapper.BizStockMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 多租户演示：同一接口，不同租户看到不同库存数据。
 * 前端携带 X-Tenant-Id 请求头，TenantFilter → TenantContext →
 * MyBatis-Plus TenantLineInnerInterceptor 自动加 tenant_id 条件。
 */
@RestController
@RequestMapping("/demo/stock")
public class BizStockController {

    @Autowired
    private BizStockMapper bizStockMapper;

    @GetMapping("/list")
    public ResultVo<Map<String, Object>> list() {
        List<BizStock> list = bizStockMapper.selectList(
                new LambdaQueryWrapper<BizStock>().orderByAsc(BizStock::getId));
        Map<String, Object> data = new HashMap<>();
        data.put("tenantId", TenantContext.getTenantId());
        data.put("list", list);
        return ResultVo.ok(data);
    }

    @PostMapping
    public ResultVo<Void> add(@RequestBody BizStock stock) {
        // 租户ID自动由拦截器填充，业务无需关心
        bizStockMapper.insert(stock);
        return ResultVo.ok();
    }
}