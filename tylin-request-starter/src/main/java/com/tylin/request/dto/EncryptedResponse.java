package com.tylin.request.dto;

import lombok.Data;

/**
 * 统一加密响应DTO
 * 用于返回加密后的数据给前端
 * 
 * @author reagan
 */
@Data
public class EncryptedResponse {
    
    /**
     * 初始化向量(IV)
     * 用于AES/CBC模式解密
     */
    private String iv;
    
    /**
     * 加密后的数据
     * Base64编码的加密字符串
     */
    private String data;
    
    /**
     * 时间戳
     * 用于防重放攻击
     */
    private Long timestamp;
    
    /**
     * 随机数
     * 用于防重放攻击
     */
    private String nonce;
    
    /**
     * 签名
     * 用于验证数据完整性
     */
    private String signature;
}
