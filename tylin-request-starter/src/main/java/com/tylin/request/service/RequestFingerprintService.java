package com.tylin.request.service;

import com.tylin.request.wrapper.CachedBodyHttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.DigestUtils;

import javax.servlet.http.HttpServletRequest;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Enumeration;
import java.util.StringJoiner;

/**
 * 请求指纹生成服务
 * 根据请求本身生成唯一的请求指纹，用于判断是否为重复提交
 * 
 * @author tylin
 * @since 1.0.0
 */
@Slf4j
public class RequestFingerprintService {
    
    /**
     * 生成请求指纹
     * 
     * @param request HTTP请求
     * @return 请求指纹（MD5哈希值）
     */
    public String generateFingerprint(HttpServletRequest request) {
        try {
            StringBuilder fingerprintData = new StringBuilder();
            
            // 1. 请求方法
            fingerprintData.append(request.getMethod()).append("|");
            
            // 2. 请求URI（不包含查询参数）
            String requestURI = request.getRequestURI();
            fingerprintData.append(requestURI).append("|");
            
            // 3. 查询参数（已排序）
            String queryString = request.getQueryString();
            if (queryString != null && !queryString.isEmpty()) {
                fingerprintData.append(queryString).append("|");
            }
            
            // 4. 请求头（关键请求头）
            fingerprintData.append(getHeaders(request)).append("|");
            
            // 5. 请求体（如果存在）
            if (request instanceof CachedBodyHttpServletRequest) {
                CachedBodyHttpServletRequest cachedRequest = (CachedBodyHttpServletRequest) request;
                byte[] body = cachedRequest.getCachedBody();
                if (body != null && body.length > 0) {
                    // 对于大请求体，只使用前1KB来计算指纹
                    int maxBodySize = 1024;
                    if (body.length <= maxBodySize) {
                        fingerprintData.append(new String(body, StandardCharsets.UTF_8));
                    } else {
                        // 使用前1KB + 后1KB + 总长度
                        byte[] prefix = new byte[maxBodySize];
                        System.arraycopy(body, 0, prefix, 0, maxBodySize);
                        fingerprintData.append(new String(prefix, StandardCharsets.UTF_8))
                                      .append("|")
                                      .append(body.length);
                    }
                }
            }
            
            // 生成 MD5 哈希
            String fingerprint = DigestUtils.md5DigestAsHex(
                fingerprintData.toString().getBytes(StandardCharsets.UTF_8)
            );
            
            log.debug("生成请求指纹: {} -> {}", fingerprintData.toString(), fingerprint);
            return fingerprint;
            
        } catch (Exception e) {
            log.error("生成请求指纹失败", e);
            // 如果生成失败，返回一个基于基本信息的最小指纹
            return generateMinimalFingerprint(request);
        }
    }
    
    /**
     * 获取请求头信息（关键请求头）
     * 
     * @param request HTTP请求
     * @return 请求头字符串
     */
    private String getHeaders(HttpServletRequest request) {
        StringJoiner headers = new StringJoiner("|");
        
        // 只包含关键请求头，避免用户代理等变化较大的头影响指纹
        String[] keyHeaders = {
            "Content-Type",
            "Authorization",
            "X-Requested-With",
            "X-Forwarded-For"
        };
        
        for (String headerName : keyHeaders) {
            String headerValue = request.getHeader(headerName);
            if (headerValue != null && !headerValue.isEmpty()) {
                headers.add(headerName + ":" + headerValue);
            }
        }
        
        return headers.toString();
    }
    
    /**
     * 生成最小指纹（当完整指纹生成失败时使用）
     * 
     * @param request HTTP请求
     * @return 最小指纹
     */
    private String generateMinimalFingerprint(HttpServletRequest request) {
        StringBuilder minimalData = new StringBuilder();
        minimalData.append(request.getMethod())
                   .append("|")
                   .append(request.getRequestURI())
                   .append("|")
                   .append(request.getQueryString() != null ? request.getQueryString() : "");
        
        return DigestUtils.md5DigestAsHex(
            minimalData.toString().getBytes(StandardCharsets.UTF_8)
        );
    }
    
    /**
     * 生成包含用户信息的请求指纹
     * 
     * @param request HTTP请求
     * @param userId 用户ID（可选）
     * @return 请求指纹
     */
    public String generateFingerprintWithUser(HttpServletRequest request, String userId) {
        String fingerprint = generateFingerprint(request);
        if (userId != null && !userId.isEmpty()) {
            // 将用户ID加入到指纹中
            fingerprint = DigestUtils.md5DigestAsHex(
                (fingerprint + "|" + userId).getBytes(StandardCharsets.UTF_8)
            );
        }
        return fingerprint;
    }
}

