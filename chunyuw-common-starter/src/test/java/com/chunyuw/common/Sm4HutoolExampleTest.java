package com.chunyuw.common;

import cn.hutool.crypto.symmetric.SM4;
import cn.hutool.crypto.symmetric.SymmetricCrypto;
import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.junit.jupiter.api.Test;

import java.security.Security;

public class Sm4HutoolExampleTest {
    static {
        Security.addProvider(new BouncyCastleProvider());
    }
        @Test
    void sm4Test() {
        String key = "1234567890123456"; // 16字节密钥
        String plainText = "Hello, SM4!";

        // 1. 创建SM4对象，默认使用CBC模式[reference:15][reference:16]
        SymmetricCrypto sm4 = new SM4(key.getBytes());

        // --- 加密 ---
        String encryptHex = sm4.encryptHex(plainText); // 返回十六进制字符串[reference:17]
        System.out.println("加密结果 (Hex): " + encryptHex);

        // --- 解密 ---
        String decryptStr = sm4.decryptStr(encryptHex);
        System.out.println("解密结果: " + decryptStr);
    }
}