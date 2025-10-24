package com.tylin.common.exception.excel;

import com.tylin.common.exception.base.BaseException;

/**
 * Excel 导入异常
 * 
 * @author tylin
 * @since 1.0.0
 */
public class ExcelImportException extends BaseException {
    
    private static final long serialVersionUID = 1L;
    
    private int rowIndex;
    private String columnName;
    
    public ExcelImportException(String message) {
        super(message);
    }
    
    public ExcelImportException(String message, int rowIndex) {
        super(message);
        this.rowIndex = rowIndex;
    }
    
    public ExcelImportException(String message, int rowIndex, String columnName) {
        super(message);
        this.rowIndex = rowIndex;
        this.columnName = columnName;
    }
    
    public ExcelImportException(String message, Throwable cause) {
        super("Excel", cause.getMessage());
    }
    
    public ExcelImportException(String message, int rowIndex, Throwable cause) {
        super(message, String.valueOf(cause));
        this.rowIndex = rowIndex;
    }
    
    public int getRowIndex() {
        return rowIndex;
    }
    
    public String getColumnName() {
        return columnName;
    }
    
    @Override
    public String getMessage() {
        if (rowIndex > 0) {
            return String.format("第%d行: %s", rowIndex, super.getMessage());
        }
        return super.getMessage();
    }
}
