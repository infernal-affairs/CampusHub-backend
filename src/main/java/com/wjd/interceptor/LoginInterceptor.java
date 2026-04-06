package com.wjd.interceptor;

import com.wjd.service.RedisService;
import com.wjd.utils.CurrentUserHolder;
import com.wjd.utils.JwtUtils;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.List;

@Component
public class LoginInterceptor implements HandlerInterceptor {

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private RedisService redisService;

    private static final String JWT_BLACKLIST_PREFIX = "jwt:blacklist:";

    // 公开 GET 接口：无需登录也可访问，有 token 则解析
    private boolean isPublicGet(HttpServletRequest request) {
        if (!"GET".equalsIgnoreCase(request.getMethod())) return false;
        String path = request.getRequestURI();
        return "/api/categories".equals(path)
                || "/api/activities".equals(path)
                || path.matches("/api/activities/\\d+")
                || "/api/announcements".equals(path)
                || path.matches("/api/activities/\\d+/feedback")
                || path.matches("/api/activities/\\d+/feedback/stats");
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String authorization = request.getHeader("Authorization");

        // 公开 GET 接口：无 token 直接放行，有 token 则尝试解析
        if (isPublicGet(request) && (authorization == null || authorization.isBlank())) {
            return true;
        }

        if (authorization == null || authorization.isBlank()) {
            response.setStatus(401);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"code\":401,\"message\":\"未登录或令牌已过期\"}");
            return false;
        }

        String token = authorization.startsWith("Bearer ") ? authorization.substring(7) : authorization;
        if (!jwtUtils.validateToken(token)) {
            response.setStatus(401);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"code\":401,\"message\":\"未登录或令牌已过期\"}");
            return false;
        }

        // 检查 JWT 黑名单（已登出 token）
        if (redisService.hasKey(JWT_BLACKLIST_PREFIX + token)) {
            response.setStatus(401);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"code\":401,\"message\":\"令牌已注销，请重新登录\"}");
            return false;
        }

        Claims claims = jwtUtils.parseToken(token);

        // 仅允许 Access Token 用于接口鉴权，拒绝 Refresh Token
        String tokenType = claims.get("type", String.class);
        if (!"access".equals(tokenType)) {
            response.setStatus(401);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"code\":401,\"message\":\"令牌类型无效\"}");
            return false;
        }

        Long userId = Long.parseLong(claims.getSubject());
        @SuppressWarnings("unchecked")
        List<String> roles = claims.get("roles", List.class);

        CurrentUserHolder.setUserId(userId);
        CurrentUserHolder.setRoles(roles);

        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        CurrentUserHolder.clear();
    }
}
