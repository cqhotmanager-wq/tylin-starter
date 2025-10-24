package com.tylin.common.util.excel;

import java.lang.reflect.Field;
import java.util.List;

/**
 * Excel 验证结果
 * 
 * @author tylin
 * @since 1.0.0
 */
public class ExcelValidationResult {
    
    /**
     * 是否验证通过
     */
    private boolean valid;
    
    /**
     * 错误信息列表
     */
    private List<String> errors;
    
    /**
     * 总行数
     */
    private int totalRows;
    
    /**
     * 错误行数
     */
    private int errorRows;
    
    public ExcelValidationResult() {
        this.valid = true;
        this.errors = new java.util.ArrayList<>();
        this.totalRows = 0;
        this.errorRows = 0;
    }
    
    public boolean isValid() {
        return valid;
    }
    
    public void setValid(boolean valid) {
        this.valid = valid;
    }
    
    public List<String> getErrors() {
        return errors;
    }
    
    public void setErrors(List<String> errors) {
        this.errors = errors;
        this.errorRows = errors.size();
    }
    
    public int getTotalRows() {
        return totalRows;
    }
    
    public void setTotalRows(int totalRows) {
        this.totalRows = totalRows;
    }
    
    public int getErrorRows() {
        return errorRows;
    }
    
    public void setErrorRows(int errorRows) {
        this.errorRows = errorRows;
    }
    
    /**
     * 添加错误信息
     * 
     * @param error 错误信息
     */
    public void addError(String error) {
        this.errors.add(error);
        this.errorRows++;
        this.valid = false;
    }
    
    /**
     * 获取错误信息字符串
     * 
     * @return 错误信息字符串
     */
    public String getErrorString() {
        return String.join("; ", errors);
    }
    
    /**
     * 获取成功率
     * 
     * @return 成功率百分比
     */
    public double getSuccessRate() {
        if (totalRows == 0) {
            return 100.0;
        }
        return (double) (totalRows - errorRows) / totalRows * 100;
    }
}
