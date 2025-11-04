package com.tylin.request.filter;

import com.tylin.request.config.DuplicateSubmitConfig;
import com.tylin.request.service.RequestFingerprintService;
import com.tylin.request.storage.DuplicateSubmitStorage;
import com.tylin.request.wrapper.CachedBodyHttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.AntPathMatcher;
import org.springframework.util.StringUtils;

import javax.servlet.*;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Arrays;

/**
 * 防重复提交过滤器
 * 
 * @author tylin
 * @since 1.0.0
 */
@Slf4j
public class DuplicateSubmitFilter implements Filter {
    
    private final DuplicateSubmitConfig config;
    private final RequestFingerprintService fingerprintService;
    private final DuplicateSubmitStorage storage;
    private final AntPathMatcher pathMatcher = new AntPathMatcher();
    
    /**
     * 构造函数
     * 注意：过滤器通过 FilterRegistrationBean 手动创建，不需要 @Autowired 注解
     */
    public DuplicateSubmitFilter(DuplicateSubmitConfig config, 
                                 RequestFingerprintService fingerprintService,
                                 DuplicateSubmitStorage storage) {
        this.config = config;
        this.fingerprintService = fingerprintService;
        this.storage = storage;
    }
    
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        
        if (!config.isEnabled()) {
            chain.doFilter(request, response);
            return;
        }
        
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        
        // 检查是否应该处理此请求
        if (!shouldProcess(httpRequest)) {
            chain.doFilter(request, response);
            return;
        }
        
        try {
            // 包装请求以支持重复读取 body
            CachedBodyHttpServletRequest wrappedRequest = new CachedBodyHttpServletRequest(
                httpRequest, 
                config.getMaxBodySize()
            );
            
            // 生成请求指纹
            String fingerprint = generateFingerprint(wrappedRequest);
            String cacheKey = config.getKeyPrefix() + fingerprint;
            
            // 获取过期时间（使用配置的默认值）
            long expireTime = config.getDefaultExpireTime();
            boolean includeUserInfo = config.isIncludeUserInfo();
            
            // 如果配置了包含用户信息，重新生成指纹
            if (includeUserInfo) {
                String userId = getUserId(wrappedRequest);
                if (StringUtils.hasText(userId)) {
                    fingerprint = fingerprintService.generateFingerprintWithUser(wrappedRequest, userId);
                    cacheKey = config.getKeyPrefix() + fingerprint;
                }
            }
            
            // 检查是否重复提交
            if (storage.exists(cacheKey)) {
                log.warn("检测到重复提交，指纹: {}", fingerprint);
                String message = "请求重复提交，请稍后重试";
                
                httpResponse.setStatus(HttpServletResponse.SC_CONFLICT);
                httpResponse.setContentType("application/json;charset=UTF-8");
                httpResponse.getWriter().write("{\"code\":409,\"message\":\"" + message + "\"}");
                return;
            }
            
            // 将指纹存入存储，设置过期时间
            storage.set(cacheKey, "1", expireTime);
            
            // 继续处理请求
            chain.doFilter(wrappedRequest, response);
            
        } catch (IOException e) {
            if (e.getMessage() != null && e.getMessage().contains("请求体过大")) {
                log.error("请求体过大，无法处理", e);
                httpResponse.setStatus(HttpServletResponse.SC_REQUEST_ENTITY_TOO_LARGE);
                httpResponse.setContentType("application/json;charset=UTF-8");
                httpResponse.getWriter().write("{\"code\":413,\"message\":\"请求体过大\"}");
                return;
            }
            throw e;
        }
    }
    
    /**
     * 判断是否应该处理此请求
     */
    private boolean shouldProcess(HttpServletRequest request) {
        String method = request.getMethod();
        String path = request.getRequestURI();
        
        // 检查是否为文件上传请求，文件上传请求不做重复提交处理
        if (isMultipartRequest(request)) {
            log.debug("检测到文件上传请求，跳过重复提交检查: {}", path);
            return false;
        }
        
        // 检查HTTP方法
        if (config.isOnlyCheckWriteMethods()) {
            if (!Arrays.asList(config.getCheckMethods()).contains(method.toUpperCase())) {
                return false;
            }
        }
        
        // 检查排除路径
        if (config.getExcludePaths() != null && config.getExcludePaths().length > 0) {
            for (String excludePath : config.getExcludePaths()) {
                if (pathMatcher.match(excludePath, path)) {
                    return false;
                }
            }
        }
        
        // 检查包含路径
        if (config.getIncludePaths() != null && config.getIncludePaths().length > 0) {
            boolean matched = false;
            for (String includePath : config.getIncludePaths()) {
                if (pathMatcher.match(includePath, path)) {
                    matched = true;
                    break;
                }
            }
            if (!matched) {
                return false;
            }
        }
        
        return true;
    }
    
    /**
     * 判断是否为文件上传请求（multipart/form-data）
     */
    private boolean isMultipartRequest(HttpServletRequest request) {
        String contentType = request.getContentType();
        if (contentType == null) {
            return false;
        }
        // 检查 Content-Type 是否包含 multipart/form-data
        return contentType.toLowerCase().contains("multipart/form-data");
    }
    
    /**
     * 生成请求指纹
     */
    private String generateFingerprint(CachedBodyHttpServletRequest request) {
        return fingerprintService.generateFingerprint(request);
    }
    
    /**
     * 获取用户ID
     */
    private String getUserId(HttpServletRequest request) {
        String userId = request.getHeader(config.getUserIdHeader());
        if (StringUtils.hasText(userId)) {
            return userId;
        }
        
        // 也可以从参数中获取
        userId = request.getParameter("userId");
        if (StringUtils.hasText(userId)) {
            return userId;
        }
        
        return null;
    }
    
    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        log.info("防重复提交过滤器初始化");
    }
    
    @Override
    public void destroy() {
        log.info("防重复提交过滤器销毁");
    }
}

