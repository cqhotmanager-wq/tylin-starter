package com.chunyuw.security.handler;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * JSON格式访问拒绝处理器
 * <p>
 * 当用户已认证但权限不足访问受保护资源时，返回JSON格式的错误响应
 * 替代Spring Security默认的HTML错误页面
 *
 * <p>主要功能：
 * <ul>
 *   <li>统一返回JSON格式的403权限不足错误</li>
 *   <li>提供友好的中文错误提示</li>
 *   <li>支持RESTful API的错误响应格式</li>
 * </ul>
 *
 * <p>响应格式：
 * <pre>
 * {
 *   "code": 403,
 *   "message": "权限不足，不允许访问",
 *   "data": null
 * }
 * </pre>
 *
 * @author reagan
 * @see org.springframework.security.web.access.AccessDeniedHandler
 * @since 1.0.0
 */
@Component
public class JsonAccessDeniedHandler implements AccessDeniedHandler {

    /**
     * 处理访问拒绝的情况
     * <p>
     * 当用户已认证但权限不足访问受保护资源时调用此方法
     *
     * @param request               HTTP请求对象
     * @param response              HTTP响应对象
     * @param accessDeniedException 访问拒绝异常
     * @throws IOException IO异常
     */
    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response,
                       AccessDeniedException accessDeniedException) throws IOException {

        response.setStatus(HttpStatus.FORBIDDEN.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");

        Map<String, Object> result = new HashMap<>();
        result.put("data", null);
        result.put("code", 403);
        result.put("message", "权限不足，不允许访问");


        ObjectMapper objectMapper = new ObjectMapper();
        response.getWriter().write(objectMapper.writeValueAsString(result));
    }
}