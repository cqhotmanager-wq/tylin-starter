package com.tylin.common.util;

import lombok.extern.slf4j.Slf4j;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * AES加密工具类
 * 支持CBC模式加密解密，使用随机IV
 * 
 * @author reagan
 */
@Slf4j
public class EncryptUtils {

    private static final String ALGORITHM = "AES";
    private static final String TRANSFORMATION = "AES/CBC/PKCS5Padding";
    private static final int KEY_SIZE = 256;
    private static final int IV_SIZE = 16;

    /**
     * 生成AES密钥
     * 
     * @return Base64编码的密钥
     */
    public static String generateKey() {
        try {
            KeyGenerator keyGen = KeyGenerator.getInstance(ALGORITHM);
            keyGen.init(KEY_SIZE);
            SecretKey secretKey = keyGen.generateKey();
            return Base64.getEncoder().encodeToString(secretKey.getEncoded());
        } catch (Exception e) {
            log.error("生成AES密钥失败", e);
            throw new RuntimeException("生成AES密钥失败", e);
        }
    }

    /**
     * 生成随机IV
     * 
     * @return Base64编码的IV
     */
    public static String generateIV() {
        SecureRandom random = new SecureRandom();
        byte[] iv = new byte[IV_SIZE];
        random.nextBytes(iv);
        return Base64.getEncoder().encodeToString(iv);
    }

    /**
     * AES加密
     * 
     * @param plaintext 明文
     * @param key Base64编码的密钥
     * @param iv Base64编码的IV
     * @return 加密后的Base64字符串
     */
    public static String encrypt(String plaintext, String key, String iv) {
        try {
            SecretKeySpec secretKey = new SecretKeySpec(Base64.getDecoder().decode(key), ALGORITHM);
            IvParameterSpec ivSpec = new IvParameterSpec(Base64.getDecoder().decode(iv));
            
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.ENCRYPT_MODE, secretKey, ivSpec);
            
            byte[] encrypted = cipher.doFinal(plaintext.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(encrypted);
        } catch (Exception e) {
            log.error("AES加密失败", e);
            throw new RuntimeException("AES加密失败", e);
        }
    }

    /**
     * AES解密
     * 
     * @param encryptedText Base64编码的加密文本
     * @param key Base64编码的密钥
     * @param iv Base64编码的IV
     * @return 解密后的明文
     */
    public static String decrypt(String encryptedText, String key, String iv) {
        try {
            SecretKeySpec secretKey = new SecretKeySpec(Base64.getDecoder().decode(key), ALGORITHM);
            IvParameterSpec ivSpec = new IvParameterSpec(Base64.getDecoder().decode(iv));
            
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.DECRYPT_MODE, secretKey, ivSpec);
            
            byte[] decrypted = cipher.doFinal(Base64.getDecoder().decode(encryptedText));
            return new String(decrypted, StandardCharsets.UTF_8);
        } catch (Exception e) {
            log.error("AES解密失败", e);
            throw new RuntimeException("AES解密失败", e);
        }
    }

    /**
     * 生成加密数据包（包含IV和加密数据）
     * 
     * @param plaintext 明文
     * @param key Base64编码的密钥
     * @return 加密数据包
     */
    public static EncryptedData encryptData(String plaintext, String key) {
        String iv = generateIV();
        String encryptedText = encrypt(plaintext, key, iv);
        return new EncryptedData(iv, encryptedText);
    }

    /**
     * 解密数据包
     * 
     * @param encryptedData 加密数据包
     * @param key Base64编码的密钥
     * @return 解密后的明文
     */
    public static String decryptData(EncryptedData encryptedData, String key) {
        return decrypt(encryptedData.getEncryptedText(), key, encryptedData.getIv());
    }

    /**
     * 加密数据包类
     */
    public static class EncryptedData {
        private final String iv;
        private final String encryptedText;

        public EncryptedData(String iv, String encryptedText) {
            this.iv = iv;
            this.encryptedText = encryptedText;
        }

        public String getIv() {
            return iv;
        }

        public String getEncryptedText() {
            return encryptedText;
        }

        @Override
        public String toString() {
            return "EncryptedData{" +
                    "iv='" + iv + '\'' +
                    ", encryptedText='" + encryptedText + '\'' +
                    '}';
        }
    }
}
