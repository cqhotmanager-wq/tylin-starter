package com.tylin.security.handler;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * JSON格式认证入口点处理器
 * <p>
 * 当用户未认证访问受保护资源时，返回JSON格式的错误响应
 * 替代Spring Security默认的HTML登录页面跳转
 * 
 * <p>主要功能：
 * <ul>
 *   <li>统一返回JSON格式的401未认证错误</li>
 *   <li>根据请求头信息提供更友好的错误提示</li>
 *   <li>支持中文错误消息</li>
 * </ul>
 * 
 * <p>响应格式：
 * <pre>
 * {
 *   "code": 401,
 *   "message": "未认证，请先登录",
 *   "data": null
 * }
 * </pre>
 *
 * @author reagan
 * @since 1.0.0
 * @see org.springframework.security.web.AuthenticationEntryPoint
 */
@Component
public class JsonAuthenticationEntryPoint implements AuthenticationEntryPoint {
    
    /**
     * 处理认证失败的情况
     * <p>
     * 当用户未认证访问受保护资源时调用此方法
     * 根据请求头中的认证信息提供不同的错误提示
     * 
     * @param request HTTP请求对象
     * @param response HTTP响应对象
     * @param authException 认证异常
     * @throws IOException IO异常
     */
    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
                         AuthenticationException authException) throws IOException {
        
        response.setStatus(HttpStatus.UNAUTHORIZED.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        
        Map<String, Object> result = new HashMap<>();
        result.put("data", null);
        result.put("code", 401);
        result.put("message", "未认证，请先登录");

        // 根据具体情况提供更友好的消息
        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || authHeader.trim().isEmpty()) {
            result.put("message", "请提供认证信息（如Token）");
        } else if (authHeader.startsWith("Bearer ")) {
            result.put("message", "Token无效或已过期");
        } else {
            result.put("message", "认证失败，请检查认证信息");
        }
        
        ObjectMapper objectMapper = new ObjectMapper();
        response.getWriter().write(objectMapper.writeValueAsString(result));
    }
}
