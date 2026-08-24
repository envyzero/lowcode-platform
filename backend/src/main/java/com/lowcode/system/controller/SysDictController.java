package com.lowcode.system.controller;

import com.lowcode.common.annotation.OperLog;
import com.lowcode.common.vo.PageVo;
import com.lowcode.common.vo.ResultVo;
import com.lowcode.system.entity.SysDictData;
import com.lowcode.system.entity.SysDictType;
import com.lowcode.system.service.SysDictService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 字典管理接口。权限码：system:dict:list / add / edit / remove。
 */
@RestController
@RequestMapping("/system/dict")
public class SysDictController {

    @Autowired
    private SysDictService sysDictService;

    @GetMapping("/type/list")
    @PreAuthorize("@ss.hasPermi('system:dict:list')")
    public ResultVo<PageVo<SysDictType>> typeList(@RequestParam(defaultValue = "1") long page,
                                                  @RequestParam(defaultValue = "10") long size,
                                                  @RequestParam(required = false) String dictName,
                                                  @RequestParam(required = false) String dictType) {
        LambdaQueryWrapper<SysDictType> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(dictName)) {
            wrapper.like(SysDictType::getDictName, dictName);
        }
        if (StringUtils.hasText(dictType)) {
            wrapper.like(SysDictType::getDictType, dictType);
        }
        wrapper.orderByDesc(SysDictType::getCreateTime);
        IPage<SysDictType> result = sysDictService.page(new Page<>(page, size), wrapper);
        return ResultVo.ok(PageVo.of(result));
    }

    @PostMapping("/type")
    @OperLog(module = "字典管理", operation = "新增字典类型")
    @PreAuthorize("@ss.hasPermi('system:dict:add')")
    public ResultVo<Void> saveType(@RequestBody SysDictType dictType) {
        sysDictService.saveDictType(dictType);
        return ResultVo.ok();
    }

    @PutMapping("/type")
    @OperLog(module = "字典管理", operation = "修改字典类型")
    @PreAuthorize("@ss.hasPermi('system:dict:edit')")
    public ResultVo<Void> updateType(@RequestBody SysDictType dictType) {
        sysDictService.saveDictType(dictType);
        return ResultVo.ok();
    }

    @DeleteMapping("/type/{id}")
    @OperLog(module = "字典管理", operation = "删除字典类型")
    @PreAuthorize("@ss.hasPermi('system:dict:remove')")
    public ResultVo<Void> deleteType(@PathVariable Long id) {
        sysDictService.deleteDictType(id);
        return ResultVo.ok();
    }

    @GetMapping("/data/list/{dictType}")
    @PreAuthorize("@ss.hasPermi('system:dict:list')")
    public ResultVo<List<SysDictData>> dataList(@PathVariable String dictType) {
        return ResultVo.ok(sysDictService.listDataByType(dictType));
    }

    @PostMapping("/data")
    @OperLog(module = "字典管理", operation = "新增字典数据")
    @PreAuthorize("@ss.hasPermi('system:dict:add')")
    public ResultVo<Void> saveData(@RequestBody SysDictData data) {
        sysDictService.saveDictData(data);
        return ResultVo.ok();
    }

    @PutMapping("/data")
    @OperLog(module = "字典管理", operation = "修改字典数据")
    @PreAuthorize("@ss.hasPermi('system:dict:edit')")
    public ResultVo<Void> updateData(@RequestBody SysDictData data) {
        sysDictService.saveDictData(data);
        return ResultVo.ok();
    }

    @DeleteMapping("/data/{id}")
    @OperLog(module = "字典管理", operation = "删除字典数据")
    @PreAuthorize("@ss.hasPermi('system:dict:remove')")
    public ResultVo<Void> deleteData(@PathVariable Long id) {
        sysDictService.deleteDictData(id);
        return ResultVo.ok();
    }

    /** 所有启用字典（登录后前端可一次性拉取渲染下拉框） */
    @GetMapping("/all")
    public ResultVo<Map<String, List<SysDictData>>> all() {
        return ResultVo.ok(sysDictService.listAllDicts());
    }
}