package com.chunyuw.security.handler;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * JSON格式认证失败处理器
 * <p>
 * 当用户登录认证失败时，返回JSON格式的错误响应
 * 替代Spring Security默认的HTML错误页面
 *
 * <p>主要功能：
 * <ul>
 *   <li>统一返回JSON格式的401认证失败错误</li>
 *   <li>提供友好的中文错误提示</li>
 *   <li>支持RESTful API的错误响应格式</li>
 * </ul>
 *
 * <p>响应格式：
 * <pre>
 * {
 *   "code": 401,
 *   "msg": "用户名或密码错误",
 *   "data": null
 * }
 * </pre>
 *
 * @author reagan
 * @see org.springframework.security.web.authentication.AuthenticationFailureHandler
 * @since 1.0.0
 */
@Component
public class JsonAuthenticationFailureHandler implements AuthenticationFailureHandler {
    /**
     * 处理认证失败的情况
     * <p>
     * 当用户登录认证失败时调用此方法，返回JSON格式的错误响应
     *
     * @param request   HTTP请求对象
     * @param response  HTTP响应对象
     * @param exception 认证异常
     * @throws IOException IO异常
     */
    @Override
    public void onAuthenticationFailure(HttpServletRequest request,
                                        HttpServletResponse response,
                                        AuthenticationException exception) throws IOException {
        response.setContentType("application/json;charset=UTF-8");
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);

        Map<String, Object> result = new HashMap<>();
        result.put("code", 401);
        result.put("message", "用户名或密码错误");
        new ObjectMapper().writeValue(response.getWriter(), result);
    }
}
