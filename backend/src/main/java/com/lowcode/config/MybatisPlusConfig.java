package com.lowcode.config;

import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.TenantLineInnerInterceptor;
import com.lowcode.common.context.TenantContext;
import com.baomidou.mybatisplus.extension.plugins.handler.TenantLineHandler;
import net.sf.jsqlparser.expression.Expression;
import net.sf.jsqlparser.expression.LongValue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * MyBatis-Plus 配置。
 * 注意：MP 3.5.9+ 把分页/租户插件的 jsqlparser 拆到了独立依赖 mybatis-plus-jsqlparser，
 * 只注册空拦截器不注册 InnerInterceptor 会导致 selectPage 全量返回不真分页。
 *
 * 租户拦截器：所有表（除 ignore 列表）的查询自动追加 AND tenant_id = ?，
 * 插入时自动填充 tenant_id 列。tenant_id 来源：TenantContext（请求头 X-Tenant-Id）。
 */
@Configuration
public class MybatisPlusConfig {

    @Bean
    public MybatisPlusInterceptor mybatisPlusInterceptor() {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();
        // 租户拦截器（必须放在分页之前）
        interceptor.addInnerInterceptor(new TenantLineInnerInterceptor(new TenantLineHandler() {
            @Override
            public Expression getTenantId() {
                Long tenantId = TenantContext.getTenantId();
                return new LongValue(tenantId == null ? 1L : tenantId);
            }

            @Override
            public boolean ignoreTable(String tableName) {
                // 系统表/流程引擎表/无 tenant_id 的历史演示表不参与租户隔离
                String lower = tableName.toLowerCase();
                return lower.startsWith("sys_")
                        || lower.startsWith("act_")
                        || lower.startsWith("flw_")
                        || lower.startsWith("information_schema")
                        || lower.equals("biz_product")
                        || lower.equals("biz_order");
            }
        }));
        interceptor.addInnerInterceptor(new PaginationInnerInterceptor(DbType.MYSQL));
        return interceptor;
    }
}