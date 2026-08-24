package com.lowcode.gen.mapper;

import com.lowcode.common.annotation.DataScope;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lowcode.gen.entity.BizOrder;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

public interface BizOrderMapper extends BaseMapper<BizOrder> {

    /**
     * 按数据权限查询订单。
     * @DataScope(deptAlias="o", userAlias="o") 切面会把 SQL 片段注入 params.dataScope。
     */
    @DataScope(deptAlias = "o", userAlias = "o")
    @Select("SELECT o.* FROM biz_order o WHERE 1=1 ${params.dataScope} ORDER BY o.id")
    List<BizOrder> selectByDataScope(@Param("params") Map<String, Object> params);
}