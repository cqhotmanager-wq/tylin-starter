package com.tylin.request.example;

import com.tylin.common.annotation.Encrypted;
import com.tylin.common.response.ApiResponse;
import com.tylin.request.dto.EncryptedRequest;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * 加密传输示例Controller
 * 展示如何使用@Encrypted注解实现加密传输
 * 
 * @author reagan
 */
@Slf4j
@RestController
@RequestMapping("/api/encrypt")
@Encrypted
public class EncryptExampleController {
    
    /**
     * 用户登录DTO
     */
    @Data
    public static class UserLoginDTO {
        private String username;
        private String password;
    }
    
    /**
     * 用户信息DTO
     */
    @Data
    public static class UserInfoDTO {
        private String username;
        private String email;
        private String phone;
    }
    
    /**
     * 用户登录接口
     * 接收加密的用户登录信息，返回加密的登录结果
     * 
     * @param loginDTO 用户登录信息（自动解密）
     * @return 登录结果（自动加密）
     */
    @PostMapping("/login")
    public ApiResponse<String> login(@RequestBody UserLoginDTO loginDTO) {
        log.info("收到用户登录请求: {}", loginDTO.getUsername());
        
        // 模拟登录逻辑
        if ("admin".equals(loginDTO.getUsername()) && "123456".equals(loginDTO.getPassword())) {
            return ApiResponse.success("登录成功");
        } else {
            return ApiResponse.error(401, "用户名或密码错误");
        }
    }
    
    /**
     * 获取用户信息接口
     * 接收加密的用户ID，返回加密的用户信息
     * 
     * @param userId 用户ID（自动解密）
     * @return 用户信息（自动加密）
     */
    @GetMapping("/user/{userId}")
    public ApiResponse<UserInfoDTO> getUserInfo(@PathVariable String userId) {
        log.info("获取用户信息: {}", userId);
        
        // 模拟获取用户信息
        UserInfoDTO userInfo = new UserInfoDTO();
        userInfo.setUsername("admin");
        userInfo.setEmail("admin@example.com");
        userInfo.setPhone("13800138000");
        
        return ApiResponse.success(userInfo);
    }
    
    /**
     * 更新用户信息接口
     * 接收加密的用户信息，返回加密的更新结果
     * 
     * @param userInfo 用户信息（自动解密）
     * @return 更新结果（自动加密）
     */
    @PutMapping("/user")
    public ApiResponse<String> updateUserInfo(@RequestBody UserInfoDTO userInfo) {
        log.info("更新用户信息: {}", userInfo.getUsername());
        
        // 模拟更新逻辑
        return ApiResponse.success("用户信息更新成功");
    }
    
    /**
     * 测试原始加密请求接口
     * 手动处理加密请求，用于调试
     * 
     * @param encryptedRequest 原始加密请求
     * @return 解密后的数据
     */
    @PostMapping("/test")
    public ApiResponse<String> testEncrypt(@RequestBody EncryptedRequest encryptedRequest) {
        log.info("收到测试请求: {}", encryptedRequest);
        
        // 这里可以手动处理加密请求进行调试
        return ApiResponse.success("测试成功");
    }
}
