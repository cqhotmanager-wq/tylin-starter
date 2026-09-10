package com.chunyuw.security.filters;

import com.chunyuw.common.response.ApiResponse;
import com.chunyuw.jwt.util.JwtTokenProvider;
import com.chunyuw.security.domain.param.RefreshTokenParam;
import com.chunyuw.security.domain.response.LoginResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 刷新令牌过滤器。
 *
 * <p>仅处理刷新令牌请求，并在校验通过后返回新的访问令牌和刷新令牌。</p>
 *
 * @author reagan
 * @since 1.0.0
 */
@Slf4j
public class RefreshTokenAuthenticationFilter extends OncePerRequestFilter {

    private final ObjectMapper objectMapper = new ObjectMapper();

    private final JwtTokenProvider jwtTokenProvider;

    private final UserDetailsService userDetailsService;


    /**
     * 创建刷新令牌过滤器。
     *
     * @param jwtTokenProvider JWT 令牌提供者
     * @param userDetailsService 用户详情服务
     */
    public RefreshTokenAuthenticationFilter(JwtTokenProvider jwtTokenProvider, UserDetailsService userDetailsService) {
        this.jwtTokenProvider = jwtTokenProvider;
        this.userDetailsService = userDetailsService;
    }

    /**
     * 处理刷新令牌请求。
     *
     * @param request 请求对象
     * @param response 响应对象
     * @param filterChain 过滤器链
     * @throws ServletException servlet 异常
     * @throws IOException 读取请求体或写回响应失败时抛出
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        if (!"/auth/refresh".equals(request.getRequestURI()) || !"POST".equals(request.getMethod())) {
            filterChain.doFilter(request, response);
            return;
        }

        try {
            RefreshTokenParam refreshParam = objectMapper.readValue(request.getInputStream(), RefreshTokenParam.class);
            String refreshToken = refreshParam.getRefreshToken();

            if (refreshToken == null || !jwtTokenProvider.validateToken(refreshToken)) {
                sendErrorResponse(response, "刷新token无效或已过期");
                return;
            }

            if (!jwtTokenProvider.isRefreshToken(refreshToken)) {
                sendErrorResponse(response, "无效的刷新token类型");
                return;
            }

            String username = jwtTokenProvider.getUsername(refreshToken);

            UserDetails userDetails = userDetailsService.loadUserByUsername(username);
            List<String> authorities = userDetails.getAuthorities().stream()
                    .map(authority -> authority.getAuthority())
                    .collect(Collectors.toList());

            String newAccessToken = jwtTokenProvider.generateToken(username, authorities);
            String newRefreshToken = jwtTokenProvider.generateRefreshToken(username);

            long accessExpiresIn = jwtTokenProvider.getExpirationTime(newAccessToken) / 1000 - System.currentTimeMillis() / 1000;
            long refreshExpiresIn = jwtTokenProvider.getExpirationTime(newRefreshToken) / 1000 - System.currentTimeMillis() / 1000;

            LoginResponse loginResponse = new LoginResponse(
                    newAccessToken,
                    newRefreshToken,
                    "Bearer",
                    accessExpiresIn,
                    refreshExpiresIn);

            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write(objectMapper.writeValueAsString(ApiResponse.success(loginResponse)));

            log.debug("刷新token成功: 用户={}", username);

        } catch (Exception e) {
            log.error("刷新token过程中发生错误", e);
            sendErrorResponse(response, "刷新token失败");
        }
    }

    /**
     * 返回统一错误响应。
     *
     * @param response 响应对象
     * @param message 错误消息
     * @throws IOException 输出失败时抛出
     */
    private void sendErrorResponse(HttpServletResponse response, String message) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(objectMapper.writeValueAsString(ApiResponse.error(401, message)));
    }
}
