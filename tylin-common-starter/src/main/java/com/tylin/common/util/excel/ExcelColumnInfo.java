package com.tylin.common.util.excel;

import java.lang.reflect.Field;

/**
 * Excel 列信息
 * 
 * @author tylin
 * @since 1.0.0
 */
public class ExcelColumnInfo {
    
    /**
     * 字段名
     */
    private String fieldName;
    
    /**
     * 列名
     */
    private String columnName;
    
    /**
     * 列索引
     */
    private int index;
    
    /**
     * 是否必填
     */
    private boolean required;
    
    /**
     * 最大长度
     */
    private int maxLength;
    
    /**
     * 日期格式
     */
    private String dateFormat;
    
    /**
     * 数字格式
     */
    private String numberFormat;
    
    /**
     * 字段描述
     */
    private String description;
    
    /**
     * 字段类型
     */
    private Class<?> fieldType;
    
    public ExcelColumnInfo() {
    }
    
    public String getFieldName() {
        return fieldName;
    }
    
    public void setFieldName(String fieldName) {
        this.fieldName = fieldName;
    }
    
    public String getColumnName() {
        return columnName;
    }
    
    public void setColumnName(String columnName) {
        this.columnName = columnName;
    }
    
    public int getIndex() {
        return index;
    }
    
    public void setIndex(int index) {
        this.index = index;
    }
    
    public boolean isRequired() {
        return required;
    }
    
    public void setRequired(boolean required) {
        this.required = required;
    }
    
    public int getMaxLength() {
        return maxLength;
    }
    
    public void setMaxLength(int maxLength) {
        this.maxLength = maxLength;
    }
    
    public String getDateFormat() {
        return dateFormat;
    }
    
    public void setDateFormat(String dateFormat) {
        this.dateFormat = dateFormat;
    }
    
    public String getNumberFormat() {
        return numberFormat;
    }
    
    public void setNumberFormat(String numberFormat) {
        this.numberFormat = numberFormat;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public Class<?> getFieldType() {
        return fieldType;
    }
    
    public void setFieldType(Class<?> fieldType) {
        this.fieldType = fieldType;
    }
    
    @Override
    public String toString() {
        return "ExcelColumnInfo{" +
                "fieldName='" + fieldName + '\'' +
                ", columnName='" + columnName + '\'' +
                ", index=" + index +
                ", required=" + required +
                ", maxLength=" + maxLength +
                ", dateFormat='" + dateFormat + '\'' +
                ", numberFormat='" + numberFormat + '\'' +
                ", description='" + description + '\'' +
                ", fieldType=" + fieldType +
                '}';
    }
}
