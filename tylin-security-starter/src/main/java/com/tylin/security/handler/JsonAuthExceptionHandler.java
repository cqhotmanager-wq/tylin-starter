package com.tylin.security.handler;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * JSON格式的认证异常处理器
 * 处理未认证和权限不足的情况，返回JSON格式的错误响应
 *
 * @author reagan
 */
@Slf4j
@Component
public class JsonAuthExceptionHandler implements AuthenticationEntryPoint, AccessDeniedHandler {

    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 写入JSON响应
     */
    private void writeJson(HttpServletResponse response, int code, String msg) throws IOException {
        response.setStatus(code);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");

        Map<String, Object> body = new HashMap<>();
        body.put("code", code);
        body.put("msg", msg);
        body.put("data", null);

        response.getWriter().write(objectMapper.writeValueAsString(body));
    }

    /**
     * 处理未认证的情况
     * 当用户未登录或token无效时调用
     */
    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response, 
                        AuthenticationException authException) throws IOException, ServletException {
        log.warn("未认证访问: {} - {}", request.getRequestURI(), authException.getMessage());
        writeJson(response, 401, "未认证，请先登录");
    }

    /**
     * 处理权限不足的情况
     * 当用户已登录但权限不足时调用
     */
    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response, 
                      AccessDeniedException accessDeniedException) throws IOException, ServletException {
        log.warn("权限不足: {} - {}", request.getRequestURI(), accessDeniedException.getMessage());
        writeJson(response, 403, "权限不足，拒绝访问");
    }
}
