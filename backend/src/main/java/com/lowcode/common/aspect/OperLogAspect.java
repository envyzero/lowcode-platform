package com.lowcode.common.aspect;

import com.lowcode.common.annotation.OperLog;
import com.lowcode.security.LoginUser;
import com.lowcode.security.SecurityUtils;
import com.lowcode.system.entity.SysOperLog;
import com.lowcode.system.service.SysOperLogService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Arrays;
import java.util.stream.Collectors;

/**
 * 操作日志切面：拦截 @OperLog 标注的方法，记录模块/操作/参数/IP/耗时/结果。
 * 亮点：AOP 声明式埋点，业务代码零侵入；失败时记录异常信息。
 */
@Slf4j
@Aspect
@Component
public class OperLogAspect {

    @Autowired
    private SysOperLogService sysOperLogService;

    @Around("@annotation(operLog)")
    public Object around(ProceedingJoinPoint joinPoint, OperLog operLog) throws Throwable {
        long start = System.currentTimeMillis();
        Throwable error = null;
        Object result;
        try {
            result = joinPoint.proceed();
        } catch (Throwable t) {
            error = t;
            throw t;
        } finally {
            try {
                saveLog(joinPoint, operLog, error, System.currentTimeMillis() - start);
            } catch (Exception e) {
                log.error("记录操作日志失败", e);
            }
        }
        return result;
    }

    private void saveLog(ProceedingJoinPoint joinPoint, OperLog operLog, Throwable error, long cost) {
        SysOperLog operLogEntity = new SysOperLog();
        operLogEntity.setModule(operLog.module());
        operLogEntity.setOperation(operLog.operation());
        operLogEntity.setMethod(((MethodSignature) joinPoint.getSignature()).getMethod().getName());
        operLogEntity.setStatus(error == null ? 1 : 0);
        operLogEntity.setErrorMsg(error == null ? null : error.getMessage());
        operLogEntity.setCostMs(cost);

        // 参数序列化（截断防止超长）
        String params = Arrays.stream(joinPoint.getArgs())
                .map(a -> a == null ? "null" : a.toString())
                .collect(Collectors.joining(", "));
        operLogEntity.setRequestParam(params.length() > 2000 ? params.substring(0, 2000) : params);

        ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attrs != null) {
            HttpServletRequest request = attrs.getRequest();
            operLogEntity.setRequestUri(request.getRequestURI());
            String ip = request.getRemoteAddr();
            operLogEntity.setIp(ip);
        }
        try {
            operLogEntity.setUserId(SecurityUtils.getUserId());
            operLogEntity.setUsername(SecurityUtils.getUsername());
        } catch (Exception ignored) {
            // 未登录操作（如登录接口本身）不记录操作人
        }
        sysOperLogService.save(operLogEntity);
    }
}