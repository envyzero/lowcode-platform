package com.lowcode.gen.service;

import com.lowcode.gen.entity.BizProduct;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;

public interface BizProductService extends IService<BizProduct> {

    IPage<BizProduct> pageQuery(Page<BizProduct> page);
}