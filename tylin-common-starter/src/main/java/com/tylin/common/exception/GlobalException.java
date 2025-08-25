package com.tylin.common.exception;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * 全局异常类
 * 用于统一处理系统运行时的异常情况，提供标准化的异常信息格式
 * 继承自RuntimeException，属于非受检异常，可以在任何地方抛出
 *
 * @author reagan
 */
@EqualsAndHashCode(callSuper = true)
@Data
@AllArgsConstructor
@NoArgsConstructor
public class GlobalException extends RuntimeException {
    private static final long serialVersionUID = 1L;
    
    /**
     * 错误提示信息
     * 用于向用户展示友好的错误描述
     */
    private String message;

    /**
     * 错误编码
     * 用于标识具体的错误类型，便于错误分类和处理
     */
    private Integer code;
}