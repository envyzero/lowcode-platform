package ${packageName}.controller;

import ${packageName}.entity.${className};
import ${packageName}.service.${className}Service;
import com.lowcode.common.vo.PageVo;
import com.lowcode.common.vo.ResultVo;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * ${tableComment}接口。权限码：${meta.moduleName}:${businessName}:list / add / edit / remove。
 */
@RestController
@RequestMapping("/gen/${businessName}")
public class ${className}Controller {

    @Autowired
    private ${className}Service ${classNameLower}Service;

    @GetMapping("/list")
    public ResultVo<PageVo<${className}>> list(@RequestParam(defaultValue = "1") long page,
                                              @RequestParam(defaultValue = "10") long size) {
        IPage<${className}> result = ${classNameLower}Service.pageQuery(new Page<>(page, size));
        return ResultVo.ok(PageVo.of(result));
    }

    @GetMapping("/{id}")
    public ResultVo<${className}> detail(@PathVariable Long id) {
        return ResultVo.ok(${classNameLower}Service.getById(id));
    }

    @PostMapping
    public ResultVo<Void> create(@RequestBody ${className} entity) {
        ${classNameLower}Service.save(entity);
        return ResultVo.ok();
    }

    @PutMapping
    public ResultVo<Void> update(@RequestBody ${className} entity) {
        ${classNameLower}Service.updateById(entity);
        return ResultVo.ok();
    }

    @DeleteMapping("/{id}")
    public ResultVo<Void> delete(@PathVariable Long id) {
        ${classNameLower}Service.removeById(id);
        return ResultVo.ok();
    }
}