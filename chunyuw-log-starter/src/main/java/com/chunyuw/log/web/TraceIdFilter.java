package com.chunyuw.log.web;

import com.chunyuw.log.config.LogProperties;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.MDC;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

/**
 * 管理请求级 MDC 链路标识，确保线程复用时上下文不会泄漏。
 */
public class TraceIdFilter extends OncePerRequestFilter {
    private final LogProperties properties;

    public TraceIdFilter(LogProperties properties) {
        this.properties = properties;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String traceId = request.getHeader(properties.getTraceHeader());
        if (traceId == null || traceId.isBlank() || traceId.length() > 128) traceId = UUID.randomUUID().toString();
        MDC.put("traceId", traceId);
        response.setHeader(properties.getTraceHeader(), traceId);
        try {
            filterChain.doFilter(request, response);
        } finally {
            MDC.remove("traceId");
        }
    }
}
