package com.tylin.common.exception.excel;

import com.tylin.common.exception.base.BaseException;

/**
 * Excel 导出异常
 * 
 * @author tylin
 * @since 1.0.0
 */
public class ExcelExportException extends BaseException {
    
    private static final long serialVersionUID = 1L;

    public ExcelExportException(String message) {
        super(message);
    }
    
    public ExcelExportException(String message, Throwable cause) {
        super("Excel", cause.getMessage());
    }
    
    public ExcelExportException(Throwable cause) {
        super(cause.getMessage());
    }
}
