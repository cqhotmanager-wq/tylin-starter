package com.chunyuw.security.handler;

import com.chunyuw.common.response.ApiResponse;
import com.chunyuw.jwt.util.JwtTokenProvider;
import com.chunyuw.security.domain.response.LoginResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 登录成功响应处理器。
 *
 * <p>认证成功后统一生成访问令牌和刷新令牌，并使用项目标准响应体返回给调用方。</p>
 *
 * @author reagan
 * @since 1.0.0
 */
public class JsonAuthenticationSuccessHandler implements AuthenticationSuccessHandler {
    private final ObjectMapper objectMapper;

    private final JwtTokenProvider jwtTokenProvider;

    /**
     * 创建登录成功处理器。
     *
     * @param jwtTokenProvider JWT 令牌提供者
     * @param objectMapper JSON 序列化器
     */
    public JsonAuthenticationSuccessHandler(JwtTokenProvider jwtTokenProvider, ObjectMapper objectMapper) {
        this.jwtTokenProvider = jwtTokenProvider;
        this.objectMapper = objectMapper;
    }


    /**
     * 处理认证成功事件。
     *
     * @param request 登录请求
     * @param response 响应对象
     * @param authentication 认证结果
     * @throws IOException 序列化响应失败时抛出
     */
    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication) throws IOException {
        response.setContentType("application/json;charset=UTF-8");
        String username = authentication.getName();

        List<String> authorities = authentication.getAuthorities()
                .stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toList());

        String accessToken = jwtTokenProvider.generateToken(username, authorities);
        String refreshToken = jwtTokenProvider.generateRefreshToken(username);

        long accessExpiresIn = jwtTokenProvider.getExpirationTime(accessToken) / 1000 - System.currentTimeMillis() / 1000;
        long refreshExpiresIn = jwtTokenProvider.getExpirationTime(refreshToken) / 1000 - System.currentTimeMillis() / 1000;

        LoginResponse loginResponse = new LoginResponse(
                accessToken,
                refreshToken,
                "Bearer",
                accessExpiresIn,
                refreshExpiresIn);

        response.getWriter().write(objectMapper.writeValueAsString(ApiResponse.success(loginResponse)));
    }
}
