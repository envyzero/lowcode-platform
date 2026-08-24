package com.lowcode.generator.controller;

import com.lowcode.common.vo.ResultVo;
import com.lowcode.generator.domain.ComponentType;
import com.lowcode.generator.domain.TableMeta;
import com.lowcode.generator.service.CodeGenService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * 代码生成器接口。
 * 双引擎架构：LLM 语义分析 + 规则兜底。
 * 支持单表生成、批量多表生成与打包下载，前端配置面板对接。
 */
@RestController
@RequestMapping("/tool/gen")
public class CodeGenController {

    @Autowired
    private CodeGenService codeGenService;

    /** 所有业务表（下拉选择） */
    @GetMapping("/tables")
    public ResultVo<List<Map<String, Object>>> tables() {
        return ResultVo.ok(codeGenService.listTables());
    }

    /** 所有可创建的组件类型 */
    @GetMapping("/component-types")
    public ResultVo<List<Map<String, Object>>> componentTypes() {
        List<Map<String, Object>> list = new java.util.ArrayList<>();
        for (ComponentType ct : ComponentType.values()) {
            Map<String, Object> m = new java.util.LinkedHashMap<>();
            m.put("value", ct.name());
            m.put("label", ct.getLabel());
            m.put("defaultStyle", ct.getDefaultStyle());
            m.put("defaultLayout", ct.getDefaultLayout());
            m.put("frontendOnly", ct.isFrontendOnly());
            m.put("description", ct.getDescription());
            m.put("hint", ct.getHint());
            list.add(m);
        }
        return ResultVo.ok(list);
    }

    /** 表元数据预览 */
    @GetMapping("/meta/{tableName}")
    public ResultVo<TableMeta> meta(@PathVariable String tableName) {
        return ResultVo.ok(codeGenService.getTableMeta(tableName));
    }

    /** 单表语义分析（双引擎：LLM 优先，规则兜底），可选 componentType 辅助判断 */
    @GetMapping("/suggest/{tableName}")
    public ResultVo<Map<String, Object>> suggest(@PathVariable String tableName,
                                                  @RequestParam(required = false) String componentType) {
        return ResultVo.ok(codeGenService.analyzeWithLlm(codeGenService.getTableMeta(tableName), componentType));
    }

    /** 批量语义分析 */
    @PostMapping("/suggest-batch")
    public ResultVo<List<Map<String, Object>>> suggestBatch(@RequestBody List<String> tableNames) {
        return ResultVo.ok(codeGenService.analyzeBatch(tableNames));
    }

    /** 生成全部代码文件（style: auto/front/admin，可选 componentType） */
    @GetMapping("/generate/{tableName}")
    public ResultVo<Map<String, String>> generate(@PathVariable String tableName,
                                                  @RequestParam(required = false, defaultValue = "auto") String style,
                                                  @RequestParam(required = false) String componentType) {
        return ResultVo.ok(codeGenService.generateAll(tableName, style, componentType));
    }

    /** 批量生成代码（配置面板批量勾选后使用） */
    @PostMapping("/generate-batch")
    public ResultVo<Map<String, Map<String, String>>> generateBatch(@RequestBody Map<String, Object> body) {
        @SuppressWarnings("unchecked")
        List<String> tableNames = (List<String>) body.get("tableNames");
        @SuppressWarnings("unchecked")
        Map<String, String> styleMap = (Map<String, String>) body.getOrDefault("styles", Collections.emptyMap());
        return ResultVo.ok(codeGenService.generateAllBatch(tableNames, styleMap));
    }

    /** 单表打包下载 ZIP */
    @GetMapping("/download/{tableName}")
    public ResponseEntity<byte[]> download(@PathVariable String tableName,
                                           @RequestParam(required = false, defaultValue = "auto") String style,
                                           @RequestParam(required = false) String componentType) throws IOException {
        Map<String, String> files = codeGenService.generateAll(tableName, style, componentType);
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        try (ZipOutputStream zos = new ZipOutputStream(bos)) {
            for (Map.Entry<String, String> e : files.entrySet()) {
                zos.putNextEntry(new ZipEntry(resolvePath(e.getKey())));
                zos.write(e.getValue().getBytes(StandardCharsets.UTF_8));
                zos.closeEntry();
            }
        }
        String tag = files.keySet().stream().anyMatch(k -> k.endsWith("-front.vue")) ? "front" : "admin";
        String zipName = tableName + "-" + tag + "-code.zip";
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + zipName + "\"")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(bos.toByteArray());
    }

    /** 批量打包下载 ZIP（多表） */
    @PostMapping("/download-batch")
    public ResponseEntity<byte[]> downloadBatch(@RequestBody Map<String, Object> body) throws IOException {
        @SuppressWarnings("unchecked")
        List<String> tableNames = (List<String>) body.get("tableNames");
        @SuppressWarnings("unchecked")
        Map<String, String> styleMap = (Map<String, String>) body.getOrDefault("styles", Collections.emptyMap());
        Map<String, Map<String, String>> allFiles = codeGenService.generateAllBatch(tableNames, styleMap);
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        try (ZipOutputStream zos = new ZipOutputStream(bos)) {
            for (Map.Entry<String, Map<String, String>> entry : allFiles.entrySet()) {
                String tableName = entry.getKey();
                for (Map.Entry<String, String> file : entry.getValue().entrySet()) {
                    String path = resolvePath(file.getKey()).replace(
                        "src/main/java/com/lowcode/gen/",
                        "src/main/java/com/lowcode/gen/" + tableName + "/")
                        .replace("frontend/src/views/", "frontend/src/views/");
                    zos.putNextEntry(new ZipEntry(tableName + "/" + path));
                    zos.write(file.getValue().getBytes(StandardCharsets.UTF_8));
                    zos.closeEntry();
                }
            }
        }
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"batch-code.zip\"")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(bos.toByteArray());
    }

    /** 文件名 → 工程内相对路径 */
    private String resolvePath(String fileName) {
        if (fileName.endsWith("-front.vue")) {
            return "frontend/src/views/front/" + fileName;
        }
        if (fileName.endsWith(".vue")) {
            return "frontend/src/views/gen/" + fileName;
        }
        String pkg;
        if (fileName.endsWith("Mapper.java")) {
            pkg = "mapper";
        } else if (fileName.endsWith("ServiceImpl.java")) {
            pkg = "service/impl";
        } else if (fileName.endsWith("Service.java")) {
            pkg = "service";
        } else if (fileName.endsWith("Controller.java")) {
            pkg = "controller";
        } else {
            pkg = "entity";
        }
        return "backend/src/main/java/com/lowcode/gen/" + pkg + "/" + fileName;
    }
}