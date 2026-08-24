package com.lowcode.gen.service.impl;

import com.lowcode.gen.entity.BizProduct;
import com.lowcode.gen.mapper.BizProductMapper;
import com.lowcode.gen.service.BizProductService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

@Service
public class BizProductServiceImpl extends ServiceImpl<BizProductMapper, BizProduct> implements BizProductService {

    @Override
    public IPage<BizProduct> pageQuery(Page<BizProduct> page) {
        return this.page(page, null);
    }
}