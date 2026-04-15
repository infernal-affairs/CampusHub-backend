package com.wjd.aspect;

import com.wjd.annotation.OpLog;
import com.wjd.entity.OperationLog;
import com.wjd.mapper.OperationLogMapper;
import com.wjd.utils.CurrentUserHolder;
import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Aspect
@Component
public class OperationLogAspect {

    private static final Logger log = LoggerFactory.getLogger(OperationLogAspect.class);

    @Autowired
    private OperationLogMapper operationLogMapper;

    @Around("@annotation(opLog)")
    public Object around(ProceedingJoinPoint pjp, OpLog opLog) throws Throwable {
        Object result = pjp.proceed();

        try {
            Long userId = CurrentUserHolder.getUserId();
            String ip = getClientIp();

            Long targetId = extractTargetId(pjp.getArgs());

            OperationLog logEntry = new OperationLog();
            logEntry.setUserId(userId);
            logEntry.setOperationType(opLog.type());
            logEntry.setTargetType(opLog.targetType());
            logEntry.setTargetId(targetId);
            logEntry.setIpAddress(ip);

            operationLogMapper.insert(logEntry);
        } catch (Exception e) {
            log.warn("操作日志记录失败: {}", e.getMessage());
        }

        return result;
    }

    private Long extractTargetId(Object[] args) {
        if (args != null) {
            for (Object arg : args) {
                if (arg instanceof Long) return (Long) arg;
            }
        }
        return null;
    }

    private String getClientIp() {
        try {
            ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attrs != null) {
                HttpServletRequest request = attrs.getRequest();
                String ip = request.getHeader("X-Forwarded-For");
                if (ip == null || ip.isEmpty()) ip = request.getRemoteAddr();
                return ip;
            }
        } catch (Exception ignored) {}
        return null;
    }
}
