package com.tylin.request.service;

import com.tylin.common.util.EncryptUtils;
import com.tylin.request.config.EncryptConfig;
import com.tylin.request.dto.EncryptedRequest;
import com.tylin.request.dto.EncryptedResponse;
import com.tylin.request.exception.RequestErrorCode;
import com.tylin.request.exception.RequestException;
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
     * @throws RequestException 解密失败时抛出
     */
    public String decryptRequest(EncryptedRequest encryptedRequest) throws RequestException {
        try {
            // 验证配置
            validateConfiguration();
            
            // 验证请求参数
            validateRequestParameters(encryptedRequest);
            
            // 验证时间戳
            if (encryptConfig.isVerifyTimestamp()) {
                validateTimestamp(encryptedRequest.getTimestamp());
            }
            
            // 验证签名
            if (encryptConfig.isVerifySignature()) {
                validateSignature(encryptedRequest);
            }
            
            // 解密数据
            String decryptedData = EncryptUtils.decrypt(
                encryptedRequest.getData(), 
                encryptConfig.getKey(), 
                encryptedRequest.getIv()
            );
            
            log.info("请求数据解密成功");
            return decryptedData;
        } catch (RequestException e) {
            throw e;
        } catch (Exception e) {
            log.error("解密请求数据失败", e);
            throw RequestException.decryptionFailed("解密请求数据失败", encryptedRequest.getData(), e);
        }
    }
    
    /**
     * 加密响应数据
     * 
     * @param plaintext 明文数据
     * @return 加密响应
     * @throws RequestException 加密失败时抛出
     */
    public EncryptedResponse encryptResponse(String plaintext) throws RequestException {
        try {
            // 验证配置
            validateConfiguration();
            
            // 验证输入参数
            if (plaintext == null || plaintext.trim().isEmpty()) {
                throw RequestException.parameterMissing("明文数据不能为空");
            }
            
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
            
            log.info("响应数据加密成功");
            return response;
        } catch (RequestException e) {
            throw e;
        } catch (Exception e) {
            log.error("加密响应数据失败", e);
            throw RequestException.encryptionFailed("加密响应数据失败", e);
        }
    }
    
    /**
     * 验证配置参数
     * 
     * @throws RequestException 配置无效时抛出
     */
    private void validateConfiguration() throws RequestException {
        if (encryptConfig.getKey() == null || encryptConfig.getKey().trim().isEmpty()) {
            throw RequestException.configurationError("加密密钥不能为空");
        }
        
        if (encryptConfig.isVerifySignature() && 
            (encryptConfig.getSignatureKey() == null || encryptConfig.getSignatureKey().trim().isEmpty())) {
            throw RequestException.configurationError("签名密钥不能为空");
        }
    }
    
    /**
     * 验证请求参数
     * 
     * @param encryptedRequest 加密请求
     * @throws RequestException 参数无效时抛出
     */
    private void validateRequestParameters(EncryptedRequest encryptedRequest) throws RequestException {
        if (encryptedRequest == null) {
            throw RequestException.parameterMissing("加密请求不能为空");
        }
        
        if (encryptedRequest.getData() == null || encryptedRequest.getData().trim().isEmpty()) {
            throw RequestException.parameterMissing("加密数据不能为空");
        }
        
        if (encryptedRequest.getIv() == null || encryptedRequest.getIv().trim().isEmpty()) {
            throw RequestException.parameterMissing("IV不能为空");
        }
        
        if (encryptConfig.isVerifySignature() && 
            (encryptedRequest.getSignature() == null || encryptedRequest.getSignature().trim().isEmpty())) {
            throw RequestException.parameterMissing("签名不能为空");
        }
    }
    
    /**
     * 验证时间戳
     * 
     * @param timestamp 时间戳
     * @throws RequestException 时间戳无效时抛出
     */
    private void validateTimestamp(Long timestamp) throws RequestException {
        if (timestamp == null) {
            throw RequestException.parameterMissing("时间戳不能为空");
        }
        
        long currentTime = System.currentTimeMillis();
        long timeDiff = Math.abs(currentTime - timestamp);
        
        if (timeDiff > encryptConfig.getTimestampValidPeriod()) {
            throw RequestException.timestampExpired("请求已过期", timestamp);
        }
        
        // 检查时间戳是否过于未来（防止时钟不同步攻击）
        if (timestamp > currentTime + 60000) { // 允许1分钟的时钟偏差
            throw new RequestException(RequestErrorCode.TIMESTAMP_TOO_FAR_FUTURE, "时间戳过于未来", timestamp);
        }
    }
    
    /**
     * 验证签名
     * 
     * @param encryptedRequest 加密请求
     * @throws RequestException 签名验证失败时抛出
     */
    private void validateSignature(EncryptedRequest encryptedRequest) throws RequestException {
        if (encryptedRequest.getSignature() == null) {
            throw RequestException.parameterMissing("签名不能为空");
        }
        
        try {
            String expectedSignature = generateSignature(
                encryptedRequest.getData(),
                encryptedRequest.getIv(),
                encryptedRequest.getTimestamp(),
                encryptedRequest.getNonce()
            );
            
            if (!expectedSignature.equals(encryptedRequest.getSignature())) {
                throw RequestException.signatureVerificationFailed("签名验证失败", encryptedRequest.getSignature());
            }
        } catch (RequestException e) {
            throw e;
        } catch (Exception e) {
            log.error("签名验证过程中发生错误", e);
            throw new RequestException(RequestErrorCode.SIGNATURE_VERIFICATION_FAILED, "签名验证过程中发生错误", e);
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
     * @throws RequestException 签名生成失败时抛出
     */
    private String generateSignature(String data, String iv, Long timestamp, String nonce) throws RequestException {
        try {
            // 验证参数
            if (data == null || data.trim().isEmpty()) {
                throw RequestException.parameterMissing("签名数据不能为空");
            }
            if (iv == null || iv.trim().isEmpty()) {
                throw RequestException.parameterMissing("IV不能为空");
            }
            if (timestamp == null) {
                throw RequestException.parameterMissing("时间戳不能为空");
            }
            if (nonce == null || nonce.trim().isEmpty()) {
                throw RequestException.parameterMissing("随机数不能为空");
            }
            if (encryptConfig.getSignatureKey() == null || encryptConfig.getSignatureKey().trim().isEmpty()) {
                throw RequestException.configurationError("签名密钥不能为空");
            }
            
            String content = data + iv + timestamp + nonce + encryptConfig.getSignatureKey();
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(content.getBytes(StandardCharsets.UTF_8));
            String signature = Base64.getEncoder().encodeToString(hash);
            
            log.debug("签名生成成功");
            return signature;
        } catch (RequestException e) {
            throw e;
        } catch (Exception e) {
            log.error("生成签名失败", e);
            throw RequestException.signatureGenerationFailed("生成签名失败", e);
        }
    }
}
