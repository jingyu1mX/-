package com.camp.interceptor;

import com.camp.util.JwtUtil;
import io.jsonwebtoken.Claims;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * JWT 拦截器：校验登录与权限
 */
@Component
public class JwtInterceptor implements HandlerInterceptor {

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String uri = request.getRequestURI();
        // 放行路径由 WebMvcConfig 配置，此处仅做 token 校验
        String auth = request.getHeader("Authorization");
        if (auth == null || !auth.startsWith("Bearer ")) {
            response.setStatus(401);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"code\":401,\"message\":\"未登录或登录已过期\"}");
            return false;
        }
        String token = auth.substring(7);
        Claims claims = jwtUtil.parse(token);
        if (claims == null) {
            response.setStatus(401);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"code\":401,\"message\":\"登录已过期，请重新登录\"}");
            return false;
        }
        // 管理员接口鉴权
        if (uri.startsWith("/api/admin/") || uri.startsWith("/admin/")) {
            String role = claims.get("role", String.class);
            if (!"admin".equals(role)) {
                response.setStatus(403);
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"code\":403,\"message\":\"无权限访问\"}");
                return false;
            }
        }
        // 商户接口鉴权
        if (uri.startsWith("/api/merchant/") || uri.startsWith("/merchant/")) {
            String role = claims.get("role", String.class);
            if (!"merchant".equals(role)) {
                response.setStatus(403);
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"code\":403,\"message\":\"仅商户账号可访问\"}");
                return false;
            }
        }
        // 用户身份接口校验（/api/order/**、/api/user/** 仅自己）
        request.setAttribute("userId", claims.get("userId", Integer.class));
        request.setAttribute("role", claims.get("role", String.class));
        return true;
    }
}
