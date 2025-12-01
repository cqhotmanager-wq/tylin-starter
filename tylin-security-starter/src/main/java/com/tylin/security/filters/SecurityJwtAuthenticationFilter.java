package com.tylin.security.filters;

import com.tylin.jwt.util.JwtTokenProvider;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

/**
 * JWT认证过滤器
 * <p>
 * 集成到Spring Security中，用于处理JWT token的认证
 * 该过滤器会在每个请求中检查Authorization头中的JWT token，
 * 验证token的有效性并设置Spring Security的认证上下文
 * 
 * <p>主要功能：
 * <ul>
 *   <li>从请求头中提取Bearer token</li>
 *   <li>验证token的有效性和过期时间</li>
 *   <li>从token中提取用户信息和角色</li>
 *   <li>设置Spring Security认证上下文</li>
 * </ul>
 * 
 * <p>使用方式：
 * <pre>
 * Authorization: Bearer &lt;jwt-token&gt;
 * </pre>
 *
 * @author reagan
 * @since 1.0.0
 * @see com.tylin.jwt.util.JwtTokenProvider
 * @see org.springframework.web.filter.OncePerRequestFilter
 */
@Slf4j
public class SecurityJwtAuthenticationFilter extends OncePerRequestFilter {
    
    /**
     * JWT Token提供者
     * 用于验证token、提取用户信息等操作
     */
    private final JwtTokenProvider jwtTokenProvider;

    /**
     * 构造函数
     * 
     * @param jwtTokenProvider JWT Token提供者实例
     */
    public SecurityJwtAuthenticationFilter(JwtTokenProvider jwtTokenProvider) {
        this.jwtTokenProvider = jwtTokenProvider;
    }


    /**
     * 执行JWT认证过滤逻辑
     * <p>
     * 从请求头中提取JWT token，验证其有效性，
     * 如果有效则设置Spring Security认证上下文
     * 
     * @param request HTTP请求对象
     * @param response HTTP响应对象
     * @param filterChain 过滤器链
     * @throws ServletException Servlet异常
     * @throws IOException IO异常
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        
        String header = request.getHeader("Authorization");
        
        if (header != null && header.startsWith("Bearer ")) {
            String token = header.substring(7);
            
            try {
                if (jwtTokenProvider.validateToken(token)) {
                    String username = jwtTokenProvider.getUsername(token);
                    List<String> authorities = jwtTokenProvider.getAuthorities(token);
                    
                    // 创建认证对象
                    UsernamePasswordAuthenticationToken auth =
                            new UsernamePasswordAuthenticationToken(
                                    username,
                                    null,
                                    authorities.stream()
                                            .map(SimpleGrantedAuthority::new)
                                            .collect(Collectors.toList())
                            );
                    
                    // 设置到安全上下文
                    SecurityContextHolder.getContext().setAuthentication(auth);
                    
                    log.debug("JWT认证成功: 用户={}, 权限={}", username, authorities);
                } else {
                    log.debug("JWT token验证失败");
                }
            } catch (Exception e) {
                log.error("JWT认证过程中发生错误", e);
                SecurityContextHolder.clearContext();
            }
        }
        
        filterChain.doFilter(request, response);
    }
}
