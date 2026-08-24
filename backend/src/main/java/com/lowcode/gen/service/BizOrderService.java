package com.lowcode.gen.service;

import com.lowcode.common.annotation.DataScope;
import com.lowcode.gen.entity.BizOrder;
import com.lowcode.gen.mapper.BizOrderMapper;
import com.baomidou.mybatisplus.extension.service.IService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;

/**
 * 数据权限演示 Service。@DataScope 标注在 Service 方法上（AOP 对普通 Spring Bean 代理可靠）。
 */
@Service
public class BizOrderService {

    @Autowired
    private BizOrderMapper bizOrderMapper;

    @DataScope(deptAlias = "o", userAlias = "o")
    public List<BizOrder> listByDataScope(HashMap<String, Object> params) {
        return bizOrderMapper.selectByDataScope(params);
    }
}