package com.tylin.common.response;

import com.tylin.common.constant.HttpStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 统一API响应结果封装类
 * 用于统一处理所有接口的返回格式，确保前后端交互的一致性
 * 
 * @param <T> 响应数据的类型
 * @author reagan
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ApiResponse<T> {
    /**
     * 响应状态码
     * 200表示成功，其他值表示各种错误状态
     */
    private Integer code;
    
    /**
     * 响应消息
     * 用于描述操作结果或错误信息
     */
    private String message;
    
    /**
     * 响应数据
     * 具体的业务数据内容
     */
    private T data;

    /**
     * 创建成功响应
     * 
     * @param data 响应数据
     * @param <T> 数据类型
     * @return 成功响应对象
     */
    public static <T> ApiResponse<T> success(T data) {
        return new ApiResponse<>(HttpStatus.SUCCESS, "success", data);
    }

    /**
     * 创建错误响应
     * 
     * @param code 错误状态码
     * @param message 错误消息
     * @param <T> 数据类型
     * @return 错误响应对象
     */
    public static <T> ApiResponse<T> error(Integer code, String message) {
        return new ApiResponse<>(code, message, null);
    }
}

