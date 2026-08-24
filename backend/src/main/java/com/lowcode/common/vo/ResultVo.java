package com.lowcode.common.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * 统一响应结构：code=200 成功，其余为业务错误码。
 * 前后端约定只认这一个结构，方便 axios 拦截器统一处理。
 */
@Data
public class ResultVo<T> implements Serializable {

    private int code;
    private String msg;
    private T data;

    public static <T> ResultVo<T> ok() {
        return ok(null);
    }

    public static <T> ResultVo<T> ok(T data) {
        ResultVo<T> vo = new ResultVo<>();
        vo.setCode(200);
        vo.setMsg("success");
        vo.setData(data);
        return vo;
    }

    public static <T> ResultVo<T> fail(int code, String msg) {
        ResultVo<T> vo = new ResultVo<>();
        vo.setCode(code);
        vo.setMsg(msg);
        return vo;
    }
}