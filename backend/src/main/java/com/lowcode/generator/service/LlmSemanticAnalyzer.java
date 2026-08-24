package com.lowcode.generator.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.lowcode.generator.domain.ColumnMeta;
import com.lowcode.generator.domain.TableMeta;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.*;

/**
 * LLM 语义分析器：调用本地 Ollama（qwen2.5:3b）识别表的业务语义，输出推荐风格与布局。
 * 与规则引擎（analyzeStyle）形成双引擎：
 *   成功且合法 → 返回 LLM 结果（source=llm）
 *   超时/解析失败/非法枚举 → 返回 null，由调用方降级到规则引擎（source=rule）
 *
 * 面试要点：LLM+规则混合架构——大模型管语义理解，规则管确定性兜底；本地推理零成本、离线可用。
 */
@Component
public class LlmSemanticAnalyzer {

    private static final Logger log = LoggerFactory.getLogger(LlmSemanticAnalyzer.class);

    @Value("${lowcode.gen.ollama.url:http://localhost:11434}")
    private String ollamaUrl;

    @Value("${lowcode.gen.ollama.model:qwen2.5:3b}")
    private String model;

    private static final Set<String> VALID_STYLES = Set.of("admin", "front");
    private static final Set<String> VALID_LAYOUTS = Set.of("product", "order");
    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 分析表语义。成功返回 Map（含 style/layout/reasons/source），失败返回 null。
     */
    public Map<String, Object> analyze(TableMeta meta) {
        String prompt = buildPrompt(meta);
        try {
            String raw = callOllama(prompt);
            Map<String, Object> parsed = parseResponse(raw);
            if (parsed != null) {
                parsed.put("source", "llm");
                return parsed;
            }
        } catch (Exception e) {
            log.warn("LLM 语义分析失败，降级规则引擎: {}", e.getMessage());
        }
        return null;
    }

    /**
     * 批量分析多张表：只调用一次 Ollama，Prompt 中列出所有表，减少推理开销。
     * 返回 Map<tableName, result>。逐表调用（3B 小模型批量 JSON 数组输出不稳定，拆开更可靠）。
     */
    public Map<String, Map<String, Object>> analyzeBatch(List<TableMeta> metas) {
        if (metas == null || metas.isEmpty()) return Collections.emptyMap();
        Map<String, Map<String, Object>> results = new LinkedHashMap<>();
        for (TableMeta meta : metas) {
            Map<String, Object> result = analyze(meta);
            results.put(meta.getTableName(), result);
        }
        return results;
    }

    private String buildPrompt(TableMeta meta) {
        StringBuilder sb = new StringBuilder();
        sb.append("你是一个数据库表结构分析专家。分析以下数据库表的结构，判断它适合生成什么类型的前端页面。\n\n");
        sb.append("表名：").append(meta.getTableName()).append("\n");
        if (meta.getTableComment() != null && !"null".equals(meta.getTableComment())) {
            sb.append("表注释：").append(meta.getTableComment()).append("\n");
        }
        sb.append("字段列表：\n");
        for (ColumnMeta c : meta.getColumns()) {
            sb.append("  - ").append(c.getColumnName())
              .append(" (").append(c.getColumnType()).append(")")
              .append(c.getComment() != null && !"null".equals(c.getComment()) ? " -- " + c.getComment() : "")
              .append(c.isPrimaryKey() ? " [主键]" : "")
              .append("\n");
        }
        sb.append("\n判断规则：\n");
        sb.append("- front = 用户可直接购买的商品页面（必须同时有：名称列 + 价格列）。例如：商品、菜品、课程（有价格）\n");
        sb.append("- admin = 后台管理数据页面。包括：会议室、库存、字典、用户、订单、所有无价格列的表\n");
        sb.append("- layout 只在 style=front 时有意义：product=商品网格；order=订单卡片\n");
        sb.append("\n请输出严格的 JSON（不要 markdown 包裹），字段如下：\n");
        sb.append("style: \"front\" 或 \"admin\"\n");
        sb.append("layout: \"product\" 或 \"order\"\n");
        sb.append("reasons: 数组，2-3 条简短理由\n");
        sb.append("\n只输出 JSON，不要其他文字。");
        return sb.toString();
    }

    private String buildBatchPrompt(List<TableMeta> metas) {
        StringBuilder sb = new StringBuilder();
        sb.append("你是一个数据库表结构分析专家。分析以下多张数据库表的结构，判断每张表适合生成什么类型的前端页面。\n\n");
        for (TableMeta meta : metas) {
            sb.append("=== 表：").append(meta.getTableName()).append(" ===\n");
            if (meta.getTableComment() != null && !"null".equals(meta.getTableComment())) {
                sb.append("注释：").append(meta.getTableComment()).append("\n");
            }
            for (ColumnMeta c : meta.getColumns()) {
                sb.append("  - ").append(c.getColumnName())
                  .append(" (").append(c.getColumnType()).append(")")
                  .append(c.getComment() != null && !"null".equals(c.getComment()) ? " -- " + c.getComment() : "")
                  .append(c.isPrimaryKey() ? " [主键]" : "")
                  .append("\n");
            }
            sb.append("\n");
        }
        sb.append("请对每张表输出严格的 JSON 数组（不要 markdown 包裹），格式：\n");
        sb.append("[{\"tableName\":\"xxx\",\"style\":\"front|admin\",\"layout\":\"product|order\",\"reasons\":[\"...\"]},...]\n");
        sb.append("只输出 JSON，不要其他文字。");
        return sb.toString();
    }

    private String callOllama(String prompt) throws Exception {
        String url = ollamaUrl + "/api/chat";
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("model", model);
        body.put("stream", false);
        body.put("messages", List.of(
            Map.of("role", "system", "content", "你是一个数据库表结构分析专家，只输出 JSON。"),
            Map.of("role", "user", "content", prompt)
        ));
        body.put("options", Map.of("temperature", 0.1, "num_predict", 256));

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);

        ResponseEntity<String> resp = restTemplate.exchange(url, HttpMethod.POST, entity, String.class);
        JsonNode root = objectMapper.readTree(resp.getBody());
        return root.path("message").path("content").asText("");
    }

    private Map<String, Object> parseResponse(String raw) {
        if (raw == null || raw.isBlank()) return null;
        try {
            // 去掉可能的 markdown 包裹
            String json = raw.replaceAll("```json\\s*", "").replaceAll("```\\s*", "").trim();
            JsonNode node = objectMapper.readTree(json);
            if (node.has("style") && node.has("layout")) {
                String style = node.get("style").asText().toLowerCase();
                String layout = node.get("layout").asText().toLowerCase();
                if (VALID_STYLES.contains(style) && VALID_LAYOUTS.contains(layout)) {
                    List<String> reasons = new ArrayList<>();
                    JsonNode reasonsNode = node.get("reasons");
                    if (reasonsNode != null && reasonsNode.isArray()) {
                        reasonsNode.forEach(r -> reasons.add(r.asText()));
                    }
                    Map<String, Object> result = new LinkedHashMap<>();
                    result.put("style", style);
                    result.put("layout", layout);
                    result.put("reasons", reasons);
                    return result;
                }
            }
        } catch (Exception e) {
            log.warn("LLM 输出解析失败: {}", e.getMessage());
        }
        return null;
    }

    private Map<String, Map<String, Object>> parseBatchResponse(String raw, List<TableMeta> metas) {
        Map<String, Map<String, Object>> results = new LinkedHashMap<>();
        if (raw == null || raw.isBlank()) return results;
        try {
            String json = raw.replaceAll("```json\\s*", "").replaceAll("```\\s*", "").trim();
            JsonNode array = objectMapper.readTree(json);
            if (array.isArray()) {
                for (JsonNode node : array) {
                    String tableName = node.has("tableName") ? node.get("tableName").asText() : "";
                    String style = node.has("style") ? node.get("style").asText().toLowerCase() : "";
                    String layout = node.has("layout") ? node.get("layout").asText().toLowerCase() : "";
                    if (VALID_STYLES.contains(style) && VALID_LAYOUTS.contains(layout)) {
                        List<String> reasons = new ArrayList<>();
                        JsonNode reasonsNode = node.get("reasons");
                        if (reasonsNode != null && reasonsNode.isArray()) {
                            reasonsNode.forEach(r -> reasons.add(r.asText()));
                        }
                        Map<String, Object> result = new LinkedHashMap<>();
                        result.put("style", style);
                        result.put("layout", layout);
                        result.put("reasons", reasons);
                        result.put("source", "llm");
                        results.put(tableName, result);
                    }
                }
            }
        } catch (Exception e) {
            log.warn("LLM 批量输出解析失败: {}", e.getMessage());
        }
        return results;
    }
}
