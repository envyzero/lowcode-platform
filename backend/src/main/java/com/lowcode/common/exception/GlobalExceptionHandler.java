package com.lowcode.common.exception;

import com.lowcode.common.vo.ResultVo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.stream.Collectors;

/**
 * 全局异常处理器：所有异常收敛到这里，转成统一 ResultVo，避免业务代码到处 try-catch。
 * - 业务异常 BizException → 对应 code
 * - 参数校验异常 → code 400
 * - 权限不足 AccessDeniedException → code 403
 * - 未知异常 → code 500 + 日志（不向客户端泄露堆栈）
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BizException.class)
    public ResultVo<Void> handleBizException(BizException e) {
        return ResultVo.fail(e.getCode(), e.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResultVo<Void> handleValidException(MethodArgumentNotValidException e) {
        String msg = e.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining("; "));
        return ResultVo.fail(400, msg);
    }

    @ExceptionHandler(AccessDeniedException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public ResultVo<Void> handleAccessDenied(AccessDeniedException e) {
        return ResultVo.fail(403, "权限不足");
    }

    @ExceptionHandler(Exception.class)
    public ResultVo<Void> handleException(Exception e) {
        log.error("系统异常", e);
        return ResultVo.fail(500, "系统繁忙，请稍后重试");
    }
}