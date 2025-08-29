package com.tylin.request.service;

import com.tylin.common.util.EncryptUtils;
import com.tylin.request.config.EncryptConfig;
import com.tylin.request.dto.EncryptedRequest;
import com.tylin.request.dto.EncryptedResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.UUID;

/**
 * 加密服务类
 * 提供加密解密和签名验证功能
 * 
 * @author reagan
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class EncryptService {
    
    private final EncryptConfig encryptConfig;
    
    /**
     * 解密请求数据
     * 
     * @param encryptedRequest 加密请求
     * @return 解密后的JSON字符串
     */
    public String decryptRequest(EncryptedRequest encryptedRequest) {
        try {
            // 验证时间戳
            if (encryptConfig.isVerifyTimestamp()) {
                validateTimestamp(encryptedRequest.getTimestamp());
            }
            
            // 验证签名
            if (encryptConfig.isVerifySignature()) {
                validateSignature(encryptedRequest);
            }
            
            // 解密数据
            return EncryptUtils.decrypt(
                encryptedRequest.getData(), 
                encryptConfig.getKey(), 
                encryptedRequest.getIv()
            );
        } catch (Exception e) {
            log.error("解密请求数据失败", e);
            throw new RuntimeException("解密请求数据失败", e);
        }
    }
    
    /**
     * 加密响应数据
     * 
     * @param plaintext 明文数据
     * @return 加密响应
     */
    public EncryptedResponse encryptResponse(String plaintext) {
        try {
            // 生成随机IV
            String iv = EncryptUtils.generateIV();
            
            // 加密数据
            String encryptedData = EncryptUtils.encrypt(
                plaintext, 
                encryptConfig.getKey(), 
                iv
            );
            
            // 生成时间戳和随机数
            long timestamp = System.currentTimeMillis();
            String nonce = UUID.randomUUID().toString();
            
            // 生成签名
            String signature = generateSignature(encryptedData, iv, timestamp, nonce);
            
            // 构建加密响应
            EncryptedResponse response = new EncryptedResponse();
            response.setIv(iv);
            response.setData(encryptedData);
            response.setTimestamp(timestamp);
            response.setNonce(nonce);
            response.setSignature(signature);
            
            return response;
        } catch (Exception e) {
            log.error("加密响应数据失败", e);
            throw new RuntimeException("加密响应数据失败", e);
        }
    }
    
    /**
     * 验证时间戳
     * 
     * @param timestamp 时间戳
     */
    private void validateTimestamp(Long timestamp) {
        if (timestamp == null) {
            throw new RuntimeException("时间戳不能为空");
        }
        
        long currentTime = System.currentTimeMillis();
        long timeDiff = Math.abs(currentTime - timestamp);
        
        if (timeDiff > encryptConfig.getTimestampValidPeriod()) {
            throw new RuntimeException("请求已过期，时间戳: " + timestamp);
        }
    }
    
    /**
     * 验证签名
     * 
     * @param encryptedRequest 加密请求
     */
    private void validateSignature(EncryptedRequest encryptedRequest) {
        if (encryptedRequest.getSignature() == null) {
            throw new RuntimeException("签名不能为空");
        }
        
        String expectedSignature = generateSignature(
            encryptedRequest.getData(),
            encryptedRequest.getIv(),
            encryptedRequest.getTimestamp(),
            encryptedRequest.getNonce()
        );
        
        if (!expectedSignature.equals(encryptedRequest.getSignature())) {
            throw new RuntimeException("签名验证失败");
        }
    }
    
    /**
     * 生成签名
     * 
     * @param data 数据
     * @param iv IV
     * @param timestamp 时间戳
     * @param nonce 随机数
     * @return 签名
     */
    private String generateSignature(String data, String iv, Long timestamp, String nonce) {
        try {
            String content = data + iv + timestamp + nonce + encryptConfig.getSignatureKey();
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(content.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(hash);
        } catch (Exception e) {
            log.error("生成签名失败", e);
            throw new RuntimeException("生成签名失败", e);
        }
    }
}
