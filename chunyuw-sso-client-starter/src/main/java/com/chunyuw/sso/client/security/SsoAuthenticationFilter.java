package com.chunyuw.sso.client.security;

import com.chunyuw.sso.client.ChunyuwSsoClient;
import com.chunyuw.sso.client.contract.IntrospectResponse;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * SSO Bearer Token 认证过滤器。
 */
public final class SsoAuthenticationFilter extends OncePerRequestFilter {
    private final ChunyuwSsoClient client;

    public SsoAuthenticationFilter(ChunyuwSsoClient client) {
        this.client = client;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String header = request.getHeader("Authorization");
        if (header == null || !header.startsWith("Bearer ")) {
            unauthorized(response);
            return;
        }
        try {
            String token = header.substring(7).trim();
            IntrospectResponse result = client.introspect(token);
            if (!result.active()) {
                unauthorized(response);
                return;
            }
            List<SimpleGrantedAuthority> authorities = result.authorities() == null ? List.of()
                    : result.authorities().stream().map(SimpleGrantedAuthority::new).toList();
            var authentication = new UsernamePasswordAuthenticationToken(result, null, authorities);
            SecurityContextHolder.getContext().setAuthentication(authentication);
            chain.doFilter(request, response);
        } catch (Exception ex) {
            SecurityContextHolder.clearContext();
            unauthorized(response);
        }
    }

    private void unauthorized(HttpServletResponse response) throws IOException {
        SecurityContextHolder.clearContext();
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{\"code\":401,\"message\":\"未认证或令牌无效\"}");
    }
}
