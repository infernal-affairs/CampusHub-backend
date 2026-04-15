package com.wjd.aop;

import com.wjd.annotation.RequireRole;
import com.wjd.common.Result;
import com.wjd.utils.CurrentUserHolder;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 拦截带有 @RequireRole 注解的 Controller 方法，
 * 检查当前用户是否具有所需角色。
 */
@Aspect
@Component
public class RequireRoleAspect {

    @Around("@annotation(requireRole)")
    public Object checkRole(ProceedingJoinPoint joinPoint, RequireRole requireRole) throws Throwable {
        List<String> userRoles = CurrentUserHolder.getRoles();
        String[] requiredRoles = requireRole.value();

        boolean hasRole = false;
        if (userRoles != null) {
            for (String r : requiredRoles) {
                if (userRoles.contains(r)) {
                    hasRole = true;
                    break;
                }
            }
        }

        if (!hasRole) {
            return Result.error(403, "无权限访问");
        }
        return joinPoint.proceed();
    }
}
