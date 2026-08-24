package com.lowcode.gen.controller;

import com.lowcode.gen.entity.BizProduct;
import com.lowcode.gen.service.BizProductService;
import com.lowcode.common.vo.PageVo;
import com.lowcode.common.vo.ResultVo;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 商品信息接口。权限码：product:product:list / add / edit / remove。
 */
@RestController
@RequestMapping("/gen/product")
public class BizProductController {

    @Autowired
    private BizProductService bizProductService;

    @GetMapping("/list")
    public ResultVo<PageVo<BizProduct>> list(@RequestParam(defaultValue = "1") long page,
                                              @RequestParam(defaultValue = "10") long size) {
        IPage<BizProduct> result = bizProductService.pageQuery(new Page<>(page, size));
        return ResultVo.ok(PageVo.of(result));
    }

    @GetMapping("/{id}")
    public ResultVo<BizProduct> detail(@PathVariable Long id) {
        return ResultVo.ok(bizProductService.getById(id));
    }

    @PostMapping
    public ResultVo<Void> create(@RequestBody BizProduct entity) {
        bizProductService.save(entity);
        return ResultVo.ok();
    }

    @PutMapping
    public ResultVo<Void> update(@RequestBody BizProduct entity) {
        bizProductService.updateById(entity);
        return ResultVo.ok();
    }

    @DeleteMapping("/{id}")
    public ResultVo<Void> delete(@PathVariable Long id) {
        bizProductService.removeById(id);
        return ResultVo.ok();
    }
}