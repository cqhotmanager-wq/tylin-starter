package com.tylin.common.exception.excel;

import com.tylin.common.exception.base.BaseException;

/**
 * Excel 处理异常
 * 
 * @author tylin
 * @since 1.0.0
 */
public class ExcelException extends BaseException {
    
    private static final long serialVersionUID = 1L;
    
    public ExcelException(String message) {
        super(message);
    }
    
    public ExcelException(String message, Throwable cause) {
        super("Excel", cause.getMessage());
    }
    
    public ExcelException(Throwable cause) {
        super(cause.getMessage());
    }
}
