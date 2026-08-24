package com.lowcode.generator.service;

import com.lowcode.common.exception.BizException;
import com.lowcode.generator.domain.ColumnMeta;
import com.lowcode.generator.domain.ComponentType;
import com.lowcode.generator.domain.TableMeta;
import com.lowcode.generator.mapper.GeneratorMetaMapper;
import freemarker.template.Configuration;
import freemarker.template.Template;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.StringWriter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 代码生成器核心服务。
 * 双引擎架构：LLM 语义分析（Ollama qwen2.5:3b）+ 规则打分引擎，LLM 任意异常自动降级规则。
 * 流程：读 information_schema 元数据 → 组装 TableMeta → FreeMarker 渲染模板 → 输出文件内容。
 * 面试点：①双引擎混合架构（LLM 管语义、规则管确定性）②基于元数据反向建模 ③模板引擎与业务解耦
 */
@Service
public class CodeGenService {

    @Value("${spring.datasource.url}")
    private String jdbcUrl;

    @Value("${lowcode.gen.analyzer:auto}")
    private String analyzerMode; // auto=LLM优先降级 | llm=仅LLM | rule=仅规则

    @Autowired
    private GeneratorMetaMapper generatorMetaMapper;

    @Autowired
    private Configuration freemarkerConfig;

    @Autowired(required = false)
    private LlmSemanticAnalyzer llmAnalyzer;

    /** 查询当前库所有业务表（下拉选择用） */
    public List<Map<String, Object>> listTables() {
        return generatorMetaMapper.selectTables(getDbName());
    }

    /** 获取表元数据（含类型映射后的列信息） */
    public TableMeta getTableMeta(String tableName) {
        if (tableName == null || tableName.isBlank()) {
            throw new BizException("表名不能为空");
        }
        List<Map<String, Object>> rows = generatorMetaMapper.selectColumns(getDbName(), tableName);
        
        TableMeta meta = new TableMeta();
        meta.setTableName(tableName);
        meta.setClassName(underlineToCamel(tableName, true));
        meta.setClassNameLower(underlineToCamel(tableName, false));
        meta.setPackageName("com.lowcode.gen");
        meta.setModuleName(getModuleName(tableName));
        meta.setBusinessName(getModuleName(tableName));

        if (rows.isEmpty()) {
            // 表不存在，创建最小化结构（自定义页面场景）
            meta.setTableComment(tableName);
            List<ColumnMeta> columns = new ArrayList<>();
            ColumnMeta idCol = new ColumnMeta();
            idCol.setColumnName("id");
            idCol.setPropertyName("id");
            idCol.setPropertyNameCap("Id");
            idCol.setColumnType("bigint");
            idCol.setJavaType("Long");
            idCol.setComment("主键");
            idCol.setPrimaryKey(true);
            idCol.setNullable(false);
            idCol.setExtra("auto_increment");
            columns.add(idCol);
            meta.setColumns(columns);
            return meta;
        }

        Map<String, Object> tableInfo = generatorMetaMapper.selectTableComment(getDbName(), tableName);
        String comment = tableInfo != null ? String.valueOf(tableInfo.get("tableComment")) : null;
        comment = (comment == null || "null".equals(comment) || comment.isBlank()) ? tableName : comment;
        meta.setTableComment(comment);

        List<ColumnMeta> columns = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            ColumnMeta col = new ColumnMeta();
            String colName = String.valueOf(row.get("columnName"));
            col.setColumnName(colName);
            col.setPropertyName(underlineToCamel(colName, false));
            col.setPropertyNameCap(underlineToCamel(colName, true));
            col.setColumnType(String.valueOf(row.get("columnType")));
            col.setJavaType(TypeMapper.toJavaType(String.valueOf(row.get("dataType"))));
            col.setComment(String.valueOf(row.get("comment")));
            col.setPrimaryKey("PRI".equals(row.get("columnKey")));
            col.setNullable("YES".equalsIgnoreCase(String.valueOf(row.get("isNullable"))));
            col.setColumnDefault(row.get("columnDefault") == null ? null : String.valueOf(row.get("columnDefault")));
            col.setExtra(String.valueOf(row.get("extra")));
            columns.add(col);
        }
        meta.setColumns(columns);
        return meta;
    }

    /** 渲染指定模板，返回文件内容 */
    public String render(String templateName, TableMeta meta) {
        return render(templateName, meta, null);
    }

    /** 渲染指定模板（extraData：商城模板的推断字段等），返回文件内容 */
    public String render(String templateName, TableMeta meta, Map<String, Object> extraData) {
        try {
            Template template = freemarkerConfig.getTemplate("generator/" + templateName);
            Map<String, Object> data = new LinkedHashMap<>();
            data.put("meta", meta);
            // 常用计算值直接摊平，模板里少写判断
            data.put("packageName", meta.getPackageName());
            data.put("className", meta.getClassName());
            data.put("classNameLower", meta.getClassNameLower());
            data.put("businessName", meta.getBusinessName());
            data.put("tableComment", meta.getTableComment());
            if (extraData != null) {
                data.putAll(extraData);
            }
            StringWriter out = new StringWriter();
            template.process(data, out);
            return out.toString();
        } catch (Exception e) {
            throw new BizException("模板渲染失败：" + templateName + "，" + e.getMessage());
        }
    }

    /**
     * 生成全部文件。
     * style: admin=后台管理页表格；front=前台页面；auto=语义分析自动推荐
     * componentType: 用户选择的组件类型，优先级高于 style
     */
    public Map<String, String> generateAll(String tableName, String style, String componentType) {
        TableMeta meta = getTableMeta(tableName);
        String s;
        if (componentType != null && !componentType.isBlank()) {
            try {
                ComponentType ct = ComponentType.valueOf(componentType.toUpperCase());
                s = ct.getDefaultStyle();
            } catch (IllegalArgumentException e) {
                s = ("auto".equalsIgnoreCase(style) || style == null || style.isBlank()) ? "admin" : style.toLowerCase();
            }
        } else {
            s = ("auto".equalsIgnoreCase(style) || style == null || style.isBlank())
                    ? analyzeWithLlm(meta, null).get("style").toString() : style.toLowerCase();
        }
        Map<String, String> files = new LinkedHashMap<>();
        files.put(meta.getClassName() + ".java", render("entity.ftl", meta));
        files.put(meta.getClassName() + "Mapper.java", render("mapper.ftl", meta));
        files.put(meta.getClassName() + "Service.java", render("service.ftl", meta));
        files.put(meta.getClassName() + "ServiceImpl.java", render("serviceImpl.ftl", meta));
        files.put(meta.getClassName() + "Controller.java", render("controller.ftl", meta));
        if ("front".equals(s)) {
            Map<String, Object> vars = buildTemplateVars(meta);
            if (componentType != null) vars.put("componentType", componentType.toUpperCase());
            files.put(meta.getClassNameLower() + "-front.vue",
                    render("vue-front.ftl", meta, vars));
        } else {
            files.put(meta.getClassNameLower() + ".vue", render("vue.ftl", meta));
        }
        return files;
    }

    /**
     * 语义分析：根据表名+字段结构推断该表适合的页面原型（规则打分）。
     *  product：有"名称类字符串列 + 价格列" → 商品卡片列表页
     *  order：表名含订单/交易语义，或同时具备 订单号/金额/用户列 → 订单页
     *  admin：其余（库存台账、字典、纯管理数据）→ 后台表格 CRUD
     */
    public Map<String, Object> analyzeStyle(TableMeta meta) {
        String table = meta.getTableName() == null ? "" : meta.getTableName().toLowerCase();
        java.util.Set<String> props = new java.util.HashSet<>();
        ColumnMeta titleCol = null;
        ColumnMeta priceCol = null;
        boolean hasStatus = false;
        boolean hasUserRef = false;
        boolean hasOrderNo = false;
        boolean hasQtyOrWarehouse = false;
        for (ColumnMeta c : meta.getColumns()) {
            String n = c.getPropertyName();
            String nl = n.toLowerCase();
            props.add(nl);
            if ("status".equals(nl) || nl.endsWith("status")) { hasStatus = true; }
            if (nl.contains("userid") || nl.contains("buyer") || nl.contains("customer")) { hasUserRef = true; }
            if (nl.contains("orderno") || nl.contains("order_no") || nl.contains("tradeno")) { hasOrderNo = true; }
            if (nl.contains("quantity") || nl.contains("stock") || nl.contains("warehouse") || nl.contains("inventory")) { hasQtyOrWarehouse = true; }
            if (!c.isPrimaryKey() && "String".equals(c.getJavaType())
                    && (nl.contains("name") || nl.contains("title")) && titleCol == null) { titleCol = c; }
            if (("BigDecimal".equals(c.getJavaType()) || "Double".equals(c.getJavaType()) || "Float".equals(c.getJavaType()))
                    && priceCol == null) { priceCol = c; }
        }

        int orderScore = 0;
        List<String> orderWhy = new ArrayList<>();
        if (table.contains("order") || table.contains("trade") || table.contains("cart") || table.contains("pay")) {
            orderScore += 3; orderWhy.add("表名含交易语义(order/trade/cart)");
        }
        if (hasOrderNo) { orderScore += 2; orderWhy.add("存在订单号列"); }
        if (priceCol != null) { orderScore += 1; orderWhy.add("存在金额列(" + priceCol.getPropertyName() + ")"); }
        if (hasUserRef) { orderScore += 1; orderWhy.add("存在用户归属列"); }
        if (hasStatus) { orderScore += 1; orderWhy.add("存在状态列(可做订单流转标签)"); }

        int productScore = 0;
        List<String> productWhy = new ArrayList<>();
        if (titleCol != null) { productScore += 2; productWhy.add("存在名称列(" + titleCol.getPropertyName() + ")"); }
        if (priceCol != null) { productScore += 2; productWhy.add("存在价格列(" + priceCol.getPropertyName() + ")"); }
        if (table.contains("product") || table.contains("goods") || table.contains("sku") || table.contains("item")) {
            productScore += 2; productWhy.add("表名含商品语义(product/goods/sku)");
        }
        if (hasQtyOrWarehouse && priceCol == null) { productScore -= 2; }

        int adminScore = 1;
        List<String> adminWhy = new ArrayList<>();
        if (hasQtyOrWarehouse && priceCol == null) {
            adminScore += 3; adminWhy.add("数量/仓库台账特征明显，无价格，属管理数据");
        }
        if (table.startsWith("sys_")) { adminScore += 3; adminWhy.add("系统表适合后台管理"); }
        adminWhy.add("无法明确识别为商品/交易时，后台表格最稳妥");

        Map<String, Object> result = new LinkedHashMap<>();
        // 前台得分 = 商品/订单两组启发式的最高分（两者都属"前台页面"，内部布局由 buildTemplateVars 决定）
        int frontScore = Math.max(orderScore, productScore);
        List<String> frontWhy = orderScore >= productScore ? orderWhy : productWhy;
        String best = "admin";
        List<String> bestWhy = adminWhy;
        if (frontScore > adminScore) { best = "front"; bestWhy = frontWhy; }
        result.put("style", best);
        result.put("scores", Map.of("front", frontScore, "admin", adminScore));
        result.put("reasons", bestWhy);
        return result;
    }

    /**
     * 双引擎语义分析：先尝试 LLM，失败/非法结果自动降级规则引擎。
     * componentType 辅助判断：用户已选组件类型时，LLM 更准确。
     */
    public Map<String, Object> analyzeWithLlm(TableMeta meta, String componentType) {
        // 如果用户已选组件类型，直接用组件类型的默认值，不需要 LLM 猜
        if (componentType != null && !componentType.isBlank()) {
            try {
                ComponentType ct = ComponentType.valueOf(componentType.toUpperCase());
                Map<String, Object> result = new java.util.LinkedHashMap<>();
                result.put("style", ct.getDefaultStyle());
                result.put("layout", ct.getDefaultLayout());
                result.put("reasons", java.util.List.of("用户选择了「" + ct.getLabel() + "」组件类型"));
                result.put("source", "component");
                result.put("componentType", ct.name());
                result.put("frontendOnly", ct.isFrontendOnly());
                return result;
            } catch (IllegalArgumentException e) {
                // 无效枚举，继续走 LLM/规则
            }
        }
        if ("rule".equals(analyzerMode) || llmAnalyzer == null) {
            Map<String, Object> result = analyzeStyle(meta);
            result.put("source", "rule");
            return result;
        }
        if ("llm".equals(analyzerMode)) {
            Map<String, Object> llmResult = llmAnalyzer.analyze(meta);
            if (llmResult != null) return llmResult;
            throw new BizException("LLM 模式下分析失败，无法降级");
        }
        Map<String, Object> llmResult = llmAnalyzer.analyze(meta);
        if (llmResult != null) return llmResult;
        Map<String, Object> ruleResult = analyzeStyle(meta);
        ruleResult.put("source", "rule");
        return ruleResult;
    }

    /**
     * 批量语义分析（LLM 批量 + 规则兜底）。
     */
    public List<Map<String, Object>> analyzeBatch(List<String> tableNames) {
        List<Map<String, Object>> results = new ArrayList<>();
        if ("rule".equals(analyzerMode) || llmAnalyzer == null) {
            for (String t : tableNames) {
                Map<String, Object> r = analyzeStyle(getTableMeta(t));
                r.put("tableName", t);
                r.put("source", "rule");
                results.add(r);
            }
            return results;
        }
        List<TableMeta> metas = new ArrayList<>();
        for (String t : tableNames) {
            metas.add(getTableMeta(t));
        }
        Map<String, Map<String, Object>> llmResults = llmAnalyzer.analyzeBatch(metas);
        for (TableMeta meta : metas) {
            Map<String, Object> r = llmResults.getOrDefault(meta.getTableName(), null);
            if (r == null) {
                r = analyzeStyle(meta);
                r.put("source", "rule");
            }
            r.put("tableName", meta.getTableName());
            results.add(r);
        }
        return results;
    }

    /** 批量生成全部代码文件（返回表名→文件映射） */
    public Map<String, Map<String, String>> generateAllBatch(List<String> tableNames, Map<String, String> styleMap) {
        Map<String, Map<String, String>> allFiles = new LinkedHashMap<>();
        for (String t : tableNames) {
            String style = styleMap != null ? styleMap.getOrDefault(t, "auto") : "auto";
            allFiles.put(t, generateAll(t, style, null));
        }
        return allFiles;
    }

    /**
     * 前台模板变量启发式推断：
     *  标题 = 第一个名称类字符串列；价格 = 第一个小数列；状态 = status 列；
     *  元信息 = 其余字符串列（最多3个）；
     *  layoutMode = order（表名/字段含交易语义，渲染订单卡片布局） | product（默认商品网格布局）
     */
    private Map<String, Object> buildTemplateVars(TableMeta meta) {
        List<ColumnMeta> cols = meta.getColumns();
        String table = meta.getTableName() == null ? "" : meta.getTableName().toLowerCase();
        ColumnMeta title = null;
        ColumnMeta price = null;
        ColumnMeta status = null;
        boolean hasOrderNo = false;
        List<Map<String, Object>> metaFields = new ArrayList<>();
        for (ColumnMeta c : cols) {
            String n = c.getPropertyName();
            String nl = n.toLowerCase();
            if (nl.endsWith("status")) { status = c; }
            if (nl.contains("orderno") || nl.contains("order_no") || nl.contains("tradeno")) { hasOrderNo = true; }
            boolean skip = c.isPrimaryKey()
                    || nl.equals("id") || nl.equals("createtime") || nl.equals("updatetime")
                    || nl.equals("deleted") || nl.equals("tenantid");
            if (skip) {
                continue;
            }
            if ((nl.contains("name") || nl.contains("title")) && title == null
                    && ("String".equals(c.getJavaType()))) {
                title = c;
                continue;
            }
            if (("BigDecimal".equals(c.getJavaType()) || "Double".equals(c.getJavaType())
                    || "Float".equals(c.getJavaType())) && price == null) {
                price = c;
                continue;
            }
            if (metaFields.size() < 3 && "String".equals(c.getJavaType()) && c != status) {
                Map<String, Object> f = new LinkedHashMap<>();
                f.put("property", n);
                f.put("comment", c.getComment() == null ? n : c.getComment());
                metaFields.add(f);
            }
        }
        if (title == null) {
            for (ColumnMeta c : cols) {
                if (!c.isPrimaryKey() && "String".equals(c.getJavaType())) { title = c; break; }
            }
        }
        boolean orderLike = hasOrderNo
                || table.contains("order") || table.contains("trade") || table.contains("cart") || table.contains("pay");
        Map<String, Object> extra = new LinkedHashMap<>();
        extra.put("titleField", title == null ? "id" : title.getPropertyName());
        extra.put("priceField", price == null ? null : price.getPropertyName());
        extra.put("statusField", status == null ? null : status.getPropertyName());
        extra.put("metaFields", metaFields);
        extra.put("layoutMode", orderLike ? "order" : "product");
        return extra;
    }

    private String getDbName() {
        // jdbc:mysql://localhost:3306/lowcode_platform?xxx → lowcode_platform
        String url = jdbcUrl.substring(jdbcUrl.indexOf("3306/") + 5);
        int q = url.indexOf('?');
        return q > 0 ? url.substring(0, q) : url;
    }

    /** 下划线转驼峰：biz_order → bizOrder / BizOrder */
    private String underlineToCamel(String name, boolean capFirst) {
        StringBuilder sb = new StringBuilder();
        boolean upper = capFirst;
        for (char c : name.toCharArray()) {
            if (c == '_') {
                upper = true;
            } else {
                sb.append(upper ? Character.toUpperCase(c) : c);
                upper = false;
            }
        }
        return sb.toString();
    }

    /** 模块名：表名去掉 biz_/sys_ 前缀后的首段，如 biz_order_detail → order */
    private String getModuleName(String tableName) {
        String name = tableName;
        for (String prefix : new String[]{"biz_", "sys_", "gen_"}) {
            if (name.startsWith(prefix)) {
                name = name.substring(prefix.length());
                break;
            }
        }
        int idx = name.indexOf('_');
        return idx > 0 ? name.substring(0, idx) : name;
    }
}