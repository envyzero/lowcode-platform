package com.lowcode.common.vo;

import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 分页返回结构：{total, list}，前端表格组件直接消费。
 */
@Data
public class PageVo<T> implements Serializable {

    private long total;
    private List<T> list;

    public static <T> PageVo<T> of(IPage<T> page) {
        PageVo<T> vo = new PageVo<>();
        vo.setTotal(page.getTotal());
        vo.setList(page.getRecords());
        return vo;
    }
}