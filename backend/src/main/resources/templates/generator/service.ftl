package ${packageName}.service;

import ${packageName}.entity.${className};
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;

public interface ${className}Service extends IService<${className}> {

    IPage<${className}> pageQuery(Page<${className}> page);
}