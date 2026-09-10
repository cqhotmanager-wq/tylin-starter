package com.chunyuw.common.exception;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * 业务异常类
 * 用于处理业务逻辑相关的异常情况，如数据验证失败、业务规则冲突等
 * 继承自RuntimeException，属于非受检异常，可以在业务层抛出
 * 使用final修饰，防止被继承
 *
 * @author reagan
 */
@EqualsAndHashCode(callSuper = true)
@Data
@AllArgsConstructor
@NoArgsConstructor
public final class ServiceException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    /**
     * 错误提示信息
     * 用于向用户展示具体的业务错误描述
     */
    private String message;

    /**
     * 错误编码
     * 用于标识具体的业务错误类型，便于错误分类和处理
     */
    private Integer code;
}